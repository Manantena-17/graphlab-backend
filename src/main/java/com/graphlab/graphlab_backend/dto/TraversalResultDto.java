package com.graphlab.graphlab_backend.dto;

import com.graphlab.graphlab_backend.analysis.traversal.TraversalAlgorithm;

import java.util.List;

/**
 * Résultat complet d'un parcours : le résumé final et toutes les étapes.
 *
 * @param algorithm          BFS ou DFS
 * @param structure          FILE ou PILE
 * @param startNodeId        sommet de départ
 * @param visitOrder         ordre de visite des sommets
 * @param visitedCount       nombre de sommets visités
 * @param examinedEdgeCount  nombre d'arêtes distinctes examinées
 * @param checkCount         nombre de voisins examinés
 * @param unreachable        sommets non atteints depuis le départ
 * @param steps              toutes les étapes, de l'initialisation à la fin
 */
public record TraversalResultDto(
        TraversalAlgorithm algorithm,
        String structure,
        Long startNodeId,
        List<NodeRefDto> visitOrder,
        int visitedCount,
        int examinedEdgeCount,
        int checkCount,
        List<NodeRefDto> unreachable,
        List<TraversalStepDto> steps
) {}