package com.graphlab.graphlab_backend.dto;

import com.graphlab.graphlab_backend.analysis.traversal.NodeColor;
import com.graphlab.graphlab_backend.analysis.traversal.StepType;

import java.util.List;
import java.util.Map;

/**
 * Photographie du parcours après une action élémentaire.
 *
 * @param type               nature de l'étape
 * @param message            explication en français
 * @param currentNodeId      sommet en cours d'exploration (null au début et à la fin)
 * @param examinedEdge       arête examinée à cette étape (null si aucune)
 * @param colors             couleur de chaque sommet (identifiant du sommet vers couleur)
 * @param frontier           contenu de la FILE (BFS, tête en premier) ou de la PILE (DFS, sommet en dernier)
 * @param visitOrder         sommets visités jusqu'ici, dans l'ordre
 * @param treeEdges          arêtes de l'arbre de parcours (celles qui ont découvert un sommet)
 * @param examinedEdgeCount  nombre d'arêtes distinctes examinées jusqu'ici
 * @param checkCount         nombre de voisins examinés (une arête non orientée est lue des deux côtés)
 */
public record TraversalStepDto(
        StepType type,
        String message,
        Long currentNodeId,
        EdgeRefDto examinedEdge,
        Map<Long, NodeColor> colors,
        List<Long> frontier,
        List<Long> visitOrder,
        List<EdgeRefDto> treeEdges,
        int examinedEdgeCount,
        int checkCount
) {}