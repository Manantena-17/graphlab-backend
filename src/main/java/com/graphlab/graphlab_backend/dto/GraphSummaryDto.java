package com.graphlab.graphlab_backend.dto;

/** Résumé d'un graphe pour la liste des graphes sauvegardés. */
public record GraphSummaryDto(
        Long id,
        String name,
        boolean directed,
        int nodeCount,
        int edgeCount
) {}