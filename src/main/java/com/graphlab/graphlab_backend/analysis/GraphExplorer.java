package com.graphlab.graphlab_backend.analysis;

import com.graphlab.graphlab_backend.dto.ComponentsDto;
import com.graphlab.graphlab_backend.dto.GraphDto;
import com.graphlab.graphlab_backend.dto.GraphDto.EdgeDto;
import com.graphlab.graphlab_backend.dto.GraphDto.NodeDto;
import com.graphlab.graphlab_backend.dto.NodeRefDto;
import com.graphlab.graphlab_backend.dto.PathDto;
import com.graphlab.graphlab_backend.exception.NodeNotFoundException;
import com.graphlab.graphlab_backend.validation.GraphValidator;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Questions posées à un graphe : voisins, chemin, composantes, cycle.
 * Classe utilitaire sans Spring ni base de données : testable en JUnit pur.
 */
public final class GraphExplorer {

    private static final Comparator<NodeRefDto> BY_LABEL = Comparator.comparing(NodeRefDto::label);

    private GraphExplorer() {
    }

    /**
     * Sommets adjacents à {@code nodeId}.
     * Dans un graphe orienté, ce sont les successeurs (sommets atteints par une arête sortante).
     */
    public static List<NodeRefDto> neighbours(GraphDto graph, Long nodeId) {
        GraphValidator.validate(graph);
        Map<Long, NodeDto> nodes = indexNodes(graph);
        requireNode(nodes, nodeId);

        Set<Long> ids = new LinkedHashSet<>();
        for (EdgeDto edge : edgesOf(graph)) {
            if (edge.source().equals(nodeId)) {
                ids.add(edge.target());
            } else if (!graph.directed() && edge.target().equals(nodeId)) {
                ids.add(edge.source());
            }
        }
        return ids.stream().map(id -> ref(nodes.get(id))).sorted(BY_LABEL).toList();
    }

    /**
     * Plus court chemin (en nombre d'arêtes) de {@code from} à {@code to}, par parcours en largeur.
     * Le sens des arêtes est respecté dans un graphe orienté.
     */
    public static PathDto shortestPath(GraphDto graph, Long from, Long to) {
        GraphValidator.validate(graph);
        Map<Long, NodeDto> nodes = indexNodes(graph);
        requireNode(nodes, from);
        requireNode(nodes, to);

        Map<Long, List<Long>> adjacency = adjacency(graph, nodes, graph.directed());
        Map<Long, Long> parent = new HashMap<>(); // sommet -> sommet par lequel on l'a découvert
        Deque<Long> queue = new ArrayDeque<>();
        parent.put(from, null);
        queue.add(from);

        while (!queue.isEmpty()) {
            Long current = queue.poll();
            if (current.equals(to)) break;
            for (Long next : adjacency.get(current)) {
                if (!parent.containsKey(next)) {
                    parent.put(next, current);
                    queue.add(next);
                }
            }
        }

        if (!parent.containsKey(to)) {
            return new PathDto(false, 0, List.of());
        }

        LinkedList<NodeRefDto> path = new LinkedList<>();
        for (Long id = to; id != null; id = parent.get(id)) {
            path.addFirst(ref(nodes.get(id)));
        }
        return new PathDto(true, path.size() - 1, List.copyOf(path));
    }

    /** Composantes connexes (le sens des arêtes est ignoré). */
    public static ComponentsDto components(GraphDto graph) {
        GraphValidator.validate(graph);
        Map<Long, NodeDto> nodes = indexNodes(graph);
        Map<Long, List<Long>> adjacency = adjacency(graph, nodes, false);

        Set<Long> visited = new HashSet<>();
        List<List<NodeRefDto>> components = new ArrayList<>();

        for (Long start : nodes.keySet()) {
            if (!visited.add(start)) continue;

            List<NodeRefDto> component = new ArrayList<>();
            Deque<Long> queue = new ArrayDeque<>();
            queue.add(start);
            while (!queue.isEmpty()) {
                Long current = queue.poll();
                component.add(ref(nodes.get(current)));
                for (Long next : adjacency.get(current)) {
                    if (visited.add(next)) queue.add(next);
                }
            }
            component.sort(BY_LABEL);
            components.add(component);
        }
        return new ComponentsDto(components.size(), components);
    }

    /** Le graphe contient-il au moins un cycle ? */
    public static boolean hasCycle(GraphDto graph) {
        GraphValidator.validate(graph);
        return detectCycle(nodesOf(graph), edgesOf(graph), graph.directed());
    }

    /** Version sans validation, pour les appelants qui ont déjà validé le graphe. */
    static boolean detectCycle(List<NodeDto> nodes, List<EdgeDto> edges, boolean directed) {
        return directed ? hasDirectedCycle(nodes, edges) : hasUndirectedCycle(nodes, edges);
    }

    /**
     * Graphe non orienté : union-find. Une arête dont les deux extrémités sont déjà
     * dans le même groupe ferme un cycle.
     */
    private static boolean hasUndirectedCycle(List<NodeDto> nodes, List<EdgeDto> edges) {
        Map<Long, Long> root = new HashMap<>();
        for (NodeDto node : nodes) root.put(node.id(), node.id());

        for (EdgeDto edge : edges) {
            Long a = find(root, edge.source());
            Long b = find(root, edge.target());
            if (a.equals(b)) return true;
            root.put(a, b);
        }
        return false;
    }

    private static Long find(Map<Long, Long> root, Long id) {
        Long current = id;
        while (!root.get(current).equals(current)) {
            root.put(current, root.get(root.get(current))); // compression de chemin
            current = root.get(current);
        }
        return current;
    }

    /**
     * Graphe orienté : tri topologique (algorithme de Kahn). On retire tant qu'on peut
     * les sommets sans arête entrante ; s'il en reste, ils forment un cycle.
     */
    private static boolean hasDirectedCycle(List<NodeDto> nodes, List<EdgeDto> edges) {
        Map<Long, Integer> inDegree = new HashMap<>();
        Map<Long, List<Long>> successors = new HashMap<>();
        for (NodeDto node : nodes) {
            inDegree.put(node.id(), 0);
            successors.put(node.id(), new ArrayList<>());
        }
        for (EdgeDto edge : edges) {
            successors.get(edge.source()).add(edge.target());
            inDegree.merge(edge.target(), 1, Integer::sum);
        }

        Deque<Long> ready = new ArrayDeque<>();
        inDegree.forEach((id, degree) -> {
            if (degree == 0) ready.add(id);
        });

        int removed = 0;
        while (!ready.isEmpty()) {
            Long current = ready.poll();
            removed++;
            for (Long next : successors.get(current)) {
                if (inDegree.merge(next, -1, Integer::sum) == 0) ready.add(next);
            }
        }
        return removed < nodes.size();
    }

    /* ------------------------------ Utilitaires ------------------------------ */

    private static List<NodeDto> nodesOf(GraphDto graph) {
        return graph.nodes() == null ? List.of() : graph.nodes();
    }

    private static List<EdgeDto> edgesOf(GraphDto graph) {
        return graph.edges() == null ? List.of() : graph.edges();
    }

    private static Map<Long, NodeDto> indexNodes(GraphDto graph) {
        Map<Long, NodeDto> nodes = new LinkedHashMap<>();
        for (NodeDto node : nodesOf(graph)) nodes.put(node.id(), node);
        return nodes;
    }

    private static void requireNode(Map<Long, NodeDto> nodes, Long id) {
        if (id == null || !nodes.containsKey(id)) throw new NodeNotFoundException(id);
    }

    private static NodeRefDto ref(NodeDto node) {
        return new NodeRefDto(node.id(), node.label());
    }

    /** Liste d'adjacence ; {@code directed} = vrai pour respecter le sens des arêtes. */
    private static Map<Long, List<Long>> adjacency(GraphDto graph, Map<Long, NodeDto> nodes, boolean directed) {
        Map<Long, List<Long>> adjacency = new HashMap<>();
        for (Long id : nodes.keySet()) adjacency.put(id, new ArrayList<>());
        for (EdgeDto edge : edgesOf(graph)) {
            adjacency.get(edge.source()).add(edge.target());
            if (!directed) adjacency.get(edge.target()).add(edge.source());
        }
        return adjacency;
    }
}