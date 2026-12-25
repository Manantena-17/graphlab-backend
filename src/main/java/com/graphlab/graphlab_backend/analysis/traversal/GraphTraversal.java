package com.graphlab.graphlab_backend.analysis.traversal;

import com.graphlab.graphlab_backend.dto.GraphDto;
import com.graphlab.graphlab_backend.dto.GraphDto.EdgeDto;
import com.graphlab.graphlab_backend.dto.GraphDto.NodeDto;
import com.graphlab.graphlab_backend.dto.TraversalResultDto;
import com.graphlab.graphlab_backend.exception.NodeNotFoundException;
import com.graphlab.graphlab_backend.validation.GraphValidator;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.graphlab.graphlab_backend.analysis.traversal.NodeColor.BLACK;
import static com.graphlab.graphlab_backend.analysis.traversal.NodeColor.GRAY;
import static com.graphlab.graphlab_backend.analysis.traversal.NodeColor.WHITE;

/**
 * Parcours de graphe en largeur (BFS) et en profondeur (DFS), enregistrés étape par étape.
 * <p>
 * Les deux algorithmes suivent la convention du sujet d'examen : un sommet est BLANC (non visité),
 * GRIS (découvert, dans la file ou la pile) puis NOIR (entièrement exploré).
 * Les voisins sont examinés par ordre alphabétique de libellé pour que le résultat soit prévisible.
 * <p>
 * « Ordre de visite » = ordre dans lequel l'exploration d'un sommet commence.
 */
public final class GraphTraversal {

    /** Une arête vue depuis un sommet : où elle mène, et sa position dans la liste des arêtes. */
    private record Arc(Long to, int edgeIndex) {}

    private GraphTraversal() {
    }

    /**
     * Lance un parcours.
     *
     * @throws NodeNotFoundException si le sommet de départ n'existe pas
     */
    public static TraversalResultDto run(GraphDto graph, TraversalAlgorithm algorithm, Long startNodeId) {
        GraphValidator.validate(graph);

        Map<Long, NodeDto> nodes = new LinkedHashMap<>();
        if (graph.nodes() != null) {
            for (NodeDto node : graph.nodes()) nodes.put(node.id(), node);
        }
        if (startNodeId == null || !nodes.containsKey(startNodeId)) {
            throw new NodeNotFoundException(startNodeId);
        }

        List<EdgeDto> edges = graph.edges() == null ? List.of() : graph.edges();
        Map<Long, List<Arc>> adjacency = buildAdjacency(nodes, edges, graph.directed());
        TraversalRecorder recorder = new TraversalRecorder(nodes, edges, graph.directed());

        switch (algorithm) {
            case BFS -> bfs(recorder, adjacency, startNodeId);
            case DFS -> dfs(recorder, adjacency, startNodeId);
        }
        return recorder.result(algorithm, startNodeId);
    }

    /* ================================ BFS ================================ */

    /** Parcours en largeur : on explore par niveaux grâce à une FILE. */
    private static void bfs(TraversalRecorder rec, Map<Long, List<Arc>> adjacency, Long start) {
        rec.snapshot(StepType.INIT, "Initialisation : tous les sommets sont BLANCS, la file est vide.", null, null);

        rec.setColor(start, GRAY);
        rec.enqueue(start);
        rec.snapshot(StepType.START,
                "Le sommet de départ " + rec.label(start) + " devient GRIS et est enfilé.", start, null);

        while (!rec.isFrontierEmpty()) {
            Long u = rec.dequeue();
            rec.markVisited(u);
            rec.snapshot(StepType.EXPLORE,
                    "On défile " + rec.label(u) + " : début de son exploration.", u, null);

            for (Arc arc : adjacency.get(u)) {
                Long v = arc.to();
                rec.examine(arc.edgeIndex());
                String edgeText = "Arête " + rec.label(u) + rec.link() + rec.label(v) + " : ";

                if (rec.colorOf(v) == WHITE) {
                    rec.setColor(v, GRAY);
                    rec.markTreeEdge(arc.edgeIndex());
                    rec.enqueue(v);
                    rec.snapshot(StepType.DISCOVER,
                            edgeText + rec.label(v) + " est BLANC → il devient GRIS et est enfilé.",
                            u, arc.edgeIndex());
                } else {
                    rec.snapshot(StepType.SKIP,
                            edgeText + rec.label(v) + " est déjà " + TraversalRecorder.colorName(rec.colorOf(v))
                                    + ", on l'ignore.",
                            u, arc.edgeIndex());
                }
            }

            rec.setColor(u, BLACK);
            rec.snapshot(StepType.FINISH,
                    "Tous les voisins de " + rec.label(u) + " ont été examinés : " + rec.label(u) + " devient NOIR.",
                    u, null);
        }

        rec.snapshot(StepType.END, "Parcours terminé : la file est vide.", null, null);
    }

    /* ================================ DFS ================================ */

    /**
     * Parcours en profondeur : on descend le plus loin possible grâce à une PILE,
     * puis on revient en arrière (backtracking) quand un sommet n'a plus de voisin à explorer.
     * Version itérative : pas de récursion, donc pas de risque de dépassement de pile.
     */
    private static void dfs(TraversalRecorder rec, Map<Long, List<Arc>> adjacency, Long start) {
        rec.snapshot(StepType.INIT, "Initialisation : tous les sommets sont BLANCS, la pile est vide.", null, null);

        // Pour chaque sommet, position du prochain voisin à examiner (permet de reprendre où on s'était arrêté).
        Map<Long, Integer> nextNeighbour = new HashMap<>();

        rec.setColor(start, GRAY);
        rec.push(start);
        rec.markVisited(start);
        nextNeighbour.put(start, 0);
        rec.snapshot(StepType.START,
                "Le sommet de départ " + rec.label(start) + " devient GRIS, est empilé et visité.", start, null);

        while (!rec.isFrontierEmpty()) {
            Long u = rec.top();
            List<Arc> arcs = adjacency.get(u);
            int i = nextNeighbour.get(u);

            if (i < arcs.size()) {
                // Il reste un voisin à examiner pour le sommet du dessus de la pile.
                nextNeighbour.put(u, i + 1);
                Arc arc = arcs.get(i);
                Long v = arc.to();
                rec.examine(arc.edgeIndex());
                String edgeText = "Arête " + rec.label(u) + rec.link() + rec.label(v) + " : ";

                if (rec.colorOf(v) == WHITE) {
                    rec.setColor(v, GRAY);
                    rec.markTreeEdge(arc.edgeIndex());
                    rec.push(v);
                    rec.markVisited(v);
                    nextNeighbour.put(v, 0);
                    rec.snapshot(StepType.DISCOVER,
                            edgeText + rec.label(v) + " est BLANC → il devient GRIS, est empilé, on descend dedans.",
                            v, arc.edgeIndex());
                } else {
                    rec.snapshot(StepType.SKIP,
                            edgeText + rec.label(v) + " est déjà " + TraversalRecorder.colorName(rec.colorOf(v))
                                    + ", on l'ignore.",
                            u, arc.edgeIndex());
                }
            } else {
                // Plus aucun voisin à examiner : on termine ce sommet et on revient en arrière.
                rec.pop();
                rec.setColor(u, BLACK);
                rec.snapshot(StepType.FINISH,
                        "Tous les voisins de " + rec.label(u) + " ont été examinés : " + rec.label(u)
                                + " devient NOIR et est dépilé (retour en arrière).",
                        u, null);
            }
        }

        rec.snapshot(StepType.END, "Parcours terminé : la pile est vide.", null, null);
    }

    /* ============================== Utilitaires ============================== */

    /**
     * Liste d'adjacence : pour chaque sommet, ses arêtes sortantes triées par libellé du voisin.
     * En non orienté, chaque arête est ajoutée dans les deux sens.
     */
    private static Map<Long, List<Arc>> buildAdjacency(Map<Long, NodeDto> nodes, List<EdgeDto> edges, boolean directed) {
        Map<Long, List<Arc>> adjacency = new HashMap<>();
        for (Long id : nodes.keySet()) adjacency.put(id, new ArrayList<>());

        for (int i = 0; i < edges.size(); i++) {
            EdgeDto edge = edges.get(i);
            adjacency.get(edge.source()).add(new Arc(edge.target(), i));
            if (!directed) adjacency.get(edge.target()).add(new Arc(edge.source(), i));
        }

        Comparator<Arc> byLabel = Comparator.comparing(arc -> nodes.get(arc.to()).label());
        adjacency.values().forEach(list -> list.sort(byLabel));
        return adjacency;
    }
}