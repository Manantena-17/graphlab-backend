package com.graphlab.graphlab_backend.validation;

import com.graphlab.graphlab_backend.dto.GraphDto;
import com.graphlab.graphlab_backend.dto.GraphDto.EdgeDto;
import com.graphlab.graphlab_backend.dto.GraphDto.NodeDto;
import com.graphlab.graphlab_backend.exception.InvalidGraphException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Règles qui portent sur le graphe entier (et pas sur un champ isolé).
 * Classe utilitaire sans dépendance à Spring : testable en JUnit pur.
 * <ul>
 *   <li>taille maximale (100 sommets, 500 arêtes) ;</li>
 *   <li>identifiants et libellés de sommets uniques ;</li>
 *   <li>arêtes reliant des sommets existants ;</li>
 *   <li>pas de boucle ni d'arête en double (A–B et B–A sont identiques en non orienté) ;</li>
 *   <li>poids positif ou nul.</li>
 * </ul>
 */
public final class GraphValidator {

    public static final int MAX_NODES = 100;
    public static final int MAX_EDGES = 500;

    private GraphValidator() {
    }

    public static void validate(GraphDto graph) {
        List<NodeDto> nodes = graph.nodes() == null ? List.of() : graph.nodes();
        List<EdgeDto> edges = graph.edges() == null ? List.of() : graph.edges();

        if (nodes.size() > MAX_NODES) {
            throw new InvalidGraphException("Un graphe ne peut pas dépasser " + MAX_NODES + " sommets.");
        }
        if (edges.size() > MAX_EDGES) {
            throw new InvalidGraphException("Un graphe ne peut pas dépasser " + MAX_EDGES + " arêtes.");
        }

        Set<Long> ids = validateNodes(nodes);
        validateEdges(edges, ids, graph.directed());
    }

    private static Set<Long> validateNodes(List<NodeDto> nodes) {
        Set<Long> ids = new HashSet<>();
        Set<String> labels = new HashSet<>();

        for (NodeDto node : nodes) {
            if (node.id() == null) {
                throw new InvalidGraphException("Chaque sommet doit avoir un identifiant.");
            }
            if (node.label() == null || node.label().isBlank()) {
                throw new InvalidGraphException("Chaque sommet doit avoir un libellé.");
            }
            if (!ids.add(node.id())) {
                throw new InvalidGraphException("Identifiant de sommet en double : " + node.id() + ".");
            }
            if (!labels.add(node.label().trim())) {
                throw new InvalidGraphException("Libellé de sommet en double : " + node.label().trim() + ".");
            }
        }
        return ids;
    }

    private static void validateEdges(List<EdgeDto> edges, Set<Long> nodeIds, boolean directed) {
        Set<String> seen = new HashSet<>();

        for (EdgeDto edge : edges) {
            Long source = edge.source();
            Long target = edge.target();

            if (source == null || target == null) {
                throw new InvalidGraphException("Une arête doit avoir un sommet source et un sommet cible.");
            }
            if (!nodeIds.contains(source) || !nodeIds.contains(target)) {
                throw new InvalidGraphException(
                        "Arête invalide : sommet inconnu (" + source + " -> " + target + ").");
            }
            if (source.equals(target)) {
                throw new InvalidGraphException("Les boucles (sommet relié à lui-même) ne sont pas autorisées.");
            }
            if (edge.weight() != null && (edge.weight().isNaN() || edge.weight() < 0)) {
                throw new InvalidGraphException("Le poids d'une arête doit être un nombre positif ou nul.");
            }

            String key = directed
                    ? source + ">" + target
                    : Math.min(source, target) + "-" + Math.max(source, target);
            if (!seen.add(key)) {
                throw new InvalidGraphException("Arête en double entre les sommets " + source + " et " + target + ".");
            }
        }
    }
}