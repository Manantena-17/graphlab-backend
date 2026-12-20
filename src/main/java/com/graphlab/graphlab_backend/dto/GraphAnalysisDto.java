package com.graphlab.graphlab_backend.dto;

import java.util.List;

/**
 * Résultat de l'analyse d'un graphe.
 * <p>
 * Pour un graphe orienté, la connexité est « faible » : on ignore le sens des arêtes.
 *
 * @param order          ordre du graphe = nombre de sommets
 * @param size           taille du graphe = nombre d'arêtes
 * @param directed       le graphe est-il orienté ?
 * @param connected      vrai si le graphe a une seule composante connexe (un graphe vide n'est pas connexe)
 * @param componentCount nombre de composantes connexes
 * @param hasCycle       vrai si le graphe contient au moins un cycle
 * @param degrees        degré de chaque sommet
 */
public record GraphAnalysisDto(
        int order,
        int size,
        boolean directed,
        boolean connected,
        int componentCount,
        boolean hasCycle,
        List<NodeDegreeDto> degrees
) {
    /**
     * @param degree    nombre d'arêtes incidentes au sommet (entrantes + sortantes si orienté)
     * @param inDegree  degré entrant (null si le graphe est non orienté)
     * @param outDegree degré sortant (null si le graphe est non orienté)
     */
    public record NodeDegreeDto(Long nodeId, String label, int degree, Integer inDegree, Integer outDegree) {}
}