package com.graphlab.graphlab_backend.controller;

import com.graphlab.graphlab_backend.dto.DraftTraversalRequestDto;
import com.graphlab.graphlab_backend.dto.TraversalRequestDto;
import com.graphlab.graphlab_backend.dto.TraversalResultDto;
import com.graphlab.graphlab_backend.service.TraversalService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * Parcours de graphes (BFS ou DFS), avec toutes les étapes.
 * <ul>
 *   <li>{@code POST /api/graphs/{id}/traversals} : graphe sauvegardé, corps {@code {algorithm, startNodeId}} ;</li>
 *   <li>{@code POST /api/traversals} : graphe envoyé, corps {@code {graph, algorithm, startNodeId}}.</li>
 * </ul>
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class TraversalController {

    private final TraversalService service;

    public TraversalController(TraversalService service) {
        this.service = service;
    }

    @PostMapping("/graphs/{id}/traversals")
    public TraversalResultDto runSaved(@PathVariable Long id, @Valid @RequestBody TraversalRequestDto body) {
        return service.runSaved(id, body);
    }

    @PostMapping("/traversals")
    public TraversalResultDto runDraft(@Valid @RequestBody DraftTraversalRequestDto body) {
        return service.runDraft(body);
    }
}