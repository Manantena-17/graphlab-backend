package com.graphlab.graphlab_backend.analysis.pseudocode;

import com.graphlab.graphlab_backend.dto.EdgeRefDto;
import com.graphlab.graphlab_backend.dto.GraphDto;
import com.graphlab.graphlab_backend.dto.GraphDto.EdgeDto;
import com.graphlab.graphlab_backend.dto.GraphDto.NodeDto;
import com.graphlab.graphlab_backend.dto.GraphPseudoCodeDto;
import com.graphlab.graphlab_backend.dto.PseudoCodeLineDto;
import com.graphlab.graphlab_backend.validation.GraphValidator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Décrit un graphe sous forme de pseudo-code : les instructions qui le construisent
 * (partie A du premier exercice), puis ses listes d'adjacence.
 * Classe utilitaire sans Spring ni base de données : testable en JUnit pur.
 */
public final class GraphDescriber {

    private GraphDescriber() {
    }

    /** @throws com.graphlab.graphlab_backend.exception.InvalidGraphException si le graphe est incohérent */
    public static GraphPseudoCodeDto describe(GraphDto graph) {
        GraphValidator.validate(graph);

        List<NodeDto> nodes = graph.nodes() == null ? List.of() : graph.nodes();
        List<EdgeDto> edges = graph.edges() == null ? List.of() : graph.edges();
        boolean directed = graph.directed();

        List<PseudoCodeLineDto> lines = new ArrayList<>();
        lines.add(line(LineKind.BUILD_GRAPH,
                "G ← nouveau graphe " + (directed ? "orienté" : "non orienté"), null, null));

        if (nodes.isEmpty()) {
            lines.add(line(LineKind.COMMENT, "// Le graphe est vide : ajoutez des sommets.", null, null));
            return new GraphPseudoCodeDto(lines);
        }

        Map<Long, String> labels = new HashMap<>();
        for (NodeDto node : nodes) labels.put(node.id(), node.label());

        // 1. Les instructions de construction, dans l'ordre où le graphe a été dessiné.
        for (NodeDto node : nodes) {
            lines.add(line(LineKind.ADD_VERTEX, "ajouterSommet(G, " + node.label() + ")", node.id(), null));
        }
        String addEdge = directed ? "ajouterArc" : "ajouterArête";
        for (EdgeDto edge : edges) {
            String text = addEdge + "(G, " + labels.get(edge.source()) + ", " + labels.get(edge.target()) + ")";
            lines.add(line(LineKind.ADD_EDGE, text, null, new EdgeRefDto(edge.source(), edge.target())));
        }

        // 2. Les listes d'adjacence.
        lines.add(blank());
        lines.add(line(LineKind.COMMENT, "// Listes d'adjacence", null, null));

        Map<Long, List<String>> neighbours = new LinkedHashMap<>();
        for (NodeDto node : nodes) neighbours.put(node.id(), new ArrayList<>());
        for (EdgeDto edge : edges) {
            neighbours.get(edge.source()).add(labels.get(edge.target()));
            if (!directed) neighbours.get(edge.target()).add(labels.get(edge.source()));
        }

        String arrow = directed ? " → " : " : ";
        for (NodeDto node : nodes) {
            List<String> list = neighbours.get(node.id());
            list.sort(String::compareTo); // voisins par ordre alphabétique, comme les parcours
            String text = node.label() + arrow + (list.isEmpty() ? "∅" : String.join(", ", list));
            lines.add(line(LineKind.ADJACENCY, text, node.id(), null));
        }

        // 3. Les deux nombres du premier exercice : ordre et taille.
        lines.add(blank());
        lines.add(line(LineKind.COMMENT,
                "// Ordre n = " + nodes.size() + ", taille m = " + edges.size(), null, null));

        return new GraphPseudoCodeDto(lines);
    }

    private static PseudoCodeLineDto line(LineKind kind, String text, Long nodeId, EdgeRefDto edge) {
        return new PseudoCodeLineDto(kind, text, nodeId, edge);
    }

    private static PseudoCodeLineDto blank() {
        return line(LineKind.COMMENT, "", null, null);
    }
}