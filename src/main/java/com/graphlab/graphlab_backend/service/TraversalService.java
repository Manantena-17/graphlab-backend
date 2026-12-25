package com.graphlab.graphlab_backend.service;

import com.graphlab.graphlab_backend.analysis.traversal.GraphTraversal;
import com.graphlab.graphlab_backend.dto.DraftTraversalRequestDto;
import com.graphlab.graphlab_backend.dto.TraversalRequestDto;
import com.graphlab.graphlab_backend.dto.TraversalResultDto;
import org.springframework.stereotype.Service;

/** Lance les parcours BFS et DFS sur un graphe sauvegardé ou sur un brouillon. */
@Service
public class TraversalService {

    private final GraphService graphService;

    public TraversalService(GraphService graphService) {
        this.graphService = graphService;
    }

    /** Parcours d'un graphe sauvegardé en base. */
    public TraversalResultDto runSaved(Long graphId, TraversalRequestDto request) {
        return GraphTraversal.run(graphService.findById(graphId), request.algorithm(), request.startNodeId());
    }

    /** Parcours d'un graphe envoyé tel quel (brouillon du front, non sauvegardé). */
    public TraversalResultDto runDraft(DraftTraversalRequestDto request) {
        return GraphTraversal.run(request.graph(), request.algorithm(), request.startNodeId());
    }
}