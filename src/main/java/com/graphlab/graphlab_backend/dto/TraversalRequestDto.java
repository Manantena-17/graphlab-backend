package com.graphlab.graphlab_backend.dto;

import com.graphlab.graphlab_backend.analysis.traversal.TraversalAlgorithm;
import jakarta.validation.constraints.NotNull;

/** Demande de parcours sur un graphe sauvegardé. */
public record TraversalRequestDto(
        @NotNull(message = "L'algorithme est obligatoire (BFS ou DFS)")
        TraversalAlgorithm algorithm,

        @NotNull(message = "Le sommet de départ est obligatoire")
        Long startNodeId
) {}