package com.graphlab.graphlab_backend.dto

/**
 * Référence à une arête par ses deux extrémités, telles que stockées dans le graphe.
 * Fonctionne aussi pour un graphe non sauvegardé, dont les arêtes n'ont pas d'identifiant.
 */
@kotlin.jvm.JvmRecord
data class EdgeRefDto(val source: Long?, val target: Long?)