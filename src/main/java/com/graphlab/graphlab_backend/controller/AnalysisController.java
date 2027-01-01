package com.graphlab.graphlab_backend.controller;

import com.graphlab.graphlab_backend.dto.ComponentsDto;
import com.graphlab.graphlab_backend.dto.GraphAnalysisDto;
import com.graphlab.graphlab_backend.dto.GraphDto;
import com.graphlab.graphlab_backend.dto.GraphPseudoCodeDto;
import com.graphlab.graphlab_backend.dto.NodeRefDto;
import com.graphlab.graphlab_backend.dto.PathDto;
import com.graphlab.graphlab_backend.service.AnalysisService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Analyse de graphes.
 * <ul>
 *   <li>{@code POST /api/analysis} : résumé d'un graphe envoyé dans le corps (non sauvegardé) ;</li>
 *   <li>{@code GET /api/graphs/{id}/analysis} : résumé d'un graphe sauvegardé ;</li>
 *   <li>{@code GET /api/graphs/{id}/nodes/{nodeId}/neighbours} : sommets adjacents ;</li>
 *   <li>{@code GET /api/graphs/{id}/path?from=..&to=..} : plus court chemin ;</li>
 *   <li>{@code GET /api/graphs/{id}/components} : composantes connexes ;</li>
 *   <li>{@code POST /api/pseudo-code} : pseudo-code d'un graphe envoyé (non sauvegardé) ;</li>
 *   <li>{@code GET /api/graphs/{id}/pseudo-code} : pseudo-code d'un graphe sauvegardé.</li>
 * </ul>
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class AnalysisController {

    private final AnalysisService service;

    public AnalysisController(AnalysisService service) {
        this.service = service;
    }

    @PostMapping("/analysis")
    public GraphAnalysisDto analyzeDraft(@Valid @RequestBody GraphDto body) {
        return service.analyzeDraft(body);
    }

    @GetMapping("/graphs/{id}/analysis")
    public GraphAnalysisDto analyzeSaved(@PathVariable Long id) {
        return service.analyzeSaved(id);
    }

    @GetMapping("/graphs/{id}/nodes/{nodeId}/neighbours")
    public List<NodeRefDto> neighbours(@PathVariable Long id, @PathVariable Long nodeId) {
        return service.neighbours(id, nodeId);
    }

    @GetMapping("/graphs/{id}/path")
    public PathDto path(@PathVariable Long id, @RequestParam Long from, @RequestParam Long to) {
        return service.shortestPath(id, from, to);
    }

    @GetMapping("/graphs/{id}/components")
    public ComponentsDto components(@PathVariable Long id) {
        return service.components(id);
    }

    @PostMapping("/pseudo-code")
    public GraphPseudoCodeDto describeDraft(@Valid @RequestBody GraphDto body) {
        return service.describeDraft(body);
    }

    @GetMapping("/graphs/{id}/pseudo-code")
    public GraphPseudoCodeDto describeSaved(@PathVariable Long id) {
        return service.describeSaved(id);
    }
}