package com.graphlab.graphlab_backend.analysis;

import com.graphlab.graphlab_backend.dto.GraphAnalysisDto;
import com.graphlab.graphlab_backend.dto.GraphAnalysisDto.NodeDegreeDto;
import com.graphlab.graphlab_backend.dto.GraphDto;
import com.graphlab.graphlab_backend.dto.GraphDto.EdgeDto;
import com.graphlab.graphlab_backend.dto.GraphDto.NodeDto;
import com.graphlab.graphlab_backend.validation.GraphValidator;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Analyse d'un graphe : ordre, taille, degrés, connexité, cycle.
 * Classe utilitaire sans Spring ni base de données : testable en JUnit pur.
 */
public final class GraphAnalyzer {

    private GraphAnalyzer() {
    }

    /** @throws com.graphlab.graphlab_backend.exception.InvalidGraphException si le graphe est incohérent */
    public static GraphAnalysisDto analyze(GraphDto graph) {
        GraphValidator.validate(graph);

        List<NodeDto> nodes = graph.nodes() == null ? List.of() : graph.nodes();
        List<EdgeDto> edges = graph.edges() == null ? List.of() : graph.edges();
        boolean directed = graph.directed();
    
        Map<Long, Integer> degree = new LinkedHashMap<>();
        Map<Long, Integer> inDegree = new HashMap<>();
        Map<Long, Integer> outDegree = new HashMap<>();
        Map<Long, List<Long>> neighbours = new HashMap<>(); // vue non orientée, pour la connexité

        for (NodeDto node : nodes) {
            degree.put(node.id(), 0);
            inDegree.put(node.id(), 0);
            outDegree.put(node.id(), 0);
            neighbours.put(node.id(), new ArrayList<>());
        }

        for (EdgeDto edge : edges) {
            Long source = edge.source();
            Long target = edge.target();
            degree.merge(source, 1, Integer::sum);
            degree.merge(target, 1, Integer::sum);
            outDegree.merge(source, 1, Integer::sum);
            inDegree.merge(target, 1, Integer::sum);
            neighbours.get(source).add(target);
            neighbours.get(target).add(source);
        }

        List<NodeDegreeDto> degrees = nodes.stream()
                .map(n -> new NodeDegreeDto(
                        n.id(),
                        n.label(),
                        degree.get(n.id()),
                        directed ? inDegree.get(n.id()) : null,
                        directed ? outDegree.get(n.id()) : null))
                .toList();

        int components = countComponents(nodes, neighbours);

        boolean hasCycle = GraphExplorer.detectCycle(nodes, edges, directed);

        return new GraphAnalysisDto(
                nodes.size(), edges.size(), directed, components == 1, components, hasCycle, degrees);
    }

    /** Compte les composantes connexes par parcours en largeur répété. */
    private static int countComponents(List<NodeDto> nodes, Map<Long, List<Long>> neighbours) {
        Set<Long> visited = new HashSet<>();
        int components = 0;

        for (NodeDto start : nodes) {
            if (!visited.add(start.id())) continue; // déjà dans une composante

            components++;
            Deque<Long> queue = new ArrayDeque<>();
            queue.add(start.id());
            while (!queue.isEmpty()) {
                Long current = queue.poll();
                for (Long next : neighbours.get(current)) {
                    if (visited.add(next)) queue.add(next);
                }
            }
        }
        return components;
    }
}