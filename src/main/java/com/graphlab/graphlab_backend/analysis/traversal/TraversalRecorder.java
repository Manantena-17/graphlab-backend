package com.graphlab.graphlab_backend.analysis.traversal;

import com.graphlab.graphlab_backend.dto.EdgeRefDto;
import com.graphlab.graphlab_backend.dto.GraphDto.EdgeDto;
import com.graphlab.graphlab_backend.dto.GraphDto.NodeDto;
import com.graphlab.graphlab_backend.dto.NodeRefDto;
import com.graphlab.graphlab_backend.dto.TraversalResultDto;
import com.graphlab.graphlab_backend.dto.TraversalStepDto;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Mémoire d'un parcours en cours : couleurs, file ou pile, ordre de visite, compteurs.
 * Chaque appel à {@link #snapshot} fige l'état courant en une étape.
 * Les algorithmes (BFS, DFS) ne manipulent que cet objet : ils décident, il enregistre.
 */
final class TraversalRecorder {

    private final Map<Long, NodeDto> nodes;
    private final List<EdgeDto> edges;
    private final boolean directed;

    private final Map<Long, NodeColor> colors = new LinkedHashMap<>();
    private final List<Long> frontier = new ArrayList<>();      // la FILE (BFS) ou la PILE (DFS)
    private final List<Long> visitOrder = new ArrayList<>();
    private final List<EdgeRefDto> treeEdges = new ArrayList<>();
    private final Set<Integer> examinedEdges = new HashSet<>(); // indices des arêtes déjà examinées
    private int checks = 0;
    private final List<TraversalStepDto> steps = new ArrayList<>();

    TraversalRecorder(Map<Long, NodeDto> nodes, List<EdgeDto> edges, boolean directed) {
        this.nodes = nodes;
        this.edges = edges;
        this.directed = directed;
        for (Long id : nodes.keySet()) colors.put(id, NodeColor.WHITE);
    }

    /* ----------------------------- Lecture ----------------------------- */

    NodeColor colorOf(Long id) {
        return colors.get(id);
    }

    String label(Long id) {
        return nodes.get(id).label();
    }

    /** Symbole d'arête pour les messages : flèche si orienté, tiret sinon. */
    String link() {
        return directed ? "→" : "–";
    }

    /** Nom français d'une couleur, pour les messages. */
    static String colorName(NodeColor color) {
        return switch (color) {
            case WHITE -> "BLANC";
            case GRAY -> "GRIS";
            case BLACK -> "NOIR";
        };
    }

    boolean isFrontierEmpty() {
        return frontier.isEmpty();
    }

    /* ------------------------- Modification : couleurs ------------------------- */

    void setColor(Long id, NodeColor color) {
        colors.put(id, color);
    }

    /* ------------------------- Modification : FILE (BFS) ------------------------- */

    /** Enfile à la fin. */
    void enqueue(Long id) {
        frontier.add(id);
    }

    /** Défile au début : c'est le sommet le plus ancien. */
    Long dequeue() {
        return frontier.remove(0);
    }

    /* ------------------------- Modification : PILE (DFS) ------------------------- */

    /** Empile : le sommet de la pile est le dernier élément. */
    void push(Long id) {
        frontier.add(id);
    }

    /** Regarde le sommet de la pile sans le retirer. */
    Long top() {
        return frontier.get(frontier.size() - 1);
    }

    /** Retire le sommet de la pile. */
    void pop() {
        frontier.remove(frontier.size() - 1);
    }

    /* ----------------------- Modification : suivi du parcours ----------------------- */

    void markVisited(Long id) {
        visitOrder.add(id);
    }

    /** Compte l'examen d'une arête depuis l'un de ses sommets. */
    void examine(int edgeIndex) {
        checks++;
        examinedEdges.add(edgeIndex);
    }

    void markTreeEdge(int edgeIndex) {
        treeEdges.add(edgeRef(edgeIndex));
    }

    /* --------------------------------- Étapes --------------------------------- */

    /** Fige l'état actuel en une étape. Les collections sont copiées : l'étape ne change plus ensuite. */
    void snapshot(StepType type, String message, Long current, Integer edgeIndex) {
        steps.add(new TraversalStepDto(
                type,
                message,
                current,
                edgeIndex == null ? null : edgeRef(edgeIndex),
                new LinkedHashMap<>(colors),
                List.copyOf(frontier),
                List.copyOf(visitOrder),
                List.copyOf(treeEdges),
                examinedEdges.size(),
                checks));
    }

    /** Assemble le résultat final une fois le parcours terminé. */
    TraversalResultDto result(TraversalAlgorithm algorithm, Long startNodeId) {
        List<NodeRefDto> order = visitOrder.stream().map(this::ref).toList();
        List<NodeRefDto> unreachable = colors.entrySet().stream()
                .filter(e -> e.getValue() == NodeColor.WHITE)
                .map(e -> ref(e.getKey()))
                .toList();

        return new TraversalResultDto(
                algorithm,
                algorithm.structure(),
                startNodeId,
                order,
                order.size(),
                examinedEdges.size(),
                checks,
                unreachable,
                List.copyOf(steps));
    }

    private NodeRefDto ref(Long id) {
        return new NodeRefDto(id, nodes.get(id).label());
    }

    private EdgeRefDto edgeRef(int edgeIndex) {
        EdgeDto edge = edges.get(edgeIndex);
        return new EdgeRefDto(edge.source(), edge.target());
    }
}