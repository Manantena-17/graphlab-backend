package com.graphlab.graphlab_backend.dto

import com.graphlab.graphlab_backend.analysis.traversal.TraversalAlgorithm
import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull

/** Demande de parcours sur un graphe envoyé tel quel (brouillon non sauvegardé).  */
@JvmRecord
data class DraftTraversalRequestDto(
    val graph: @NotNull(message = "Le graphe est obligatoire") @Valid GraphDto?,

    val algorithm: @NotNull(message = "L'algorithme est obligatoire (BFS ou DFS)") TraversalAlgorithm?,

    val startNodeId: @NotNull(message = "Le sommet de départ est obligatoire") Long?
)