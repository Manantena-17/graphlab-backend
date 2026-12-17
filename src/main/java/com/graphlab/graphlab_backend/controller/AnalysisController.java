package com.graphlab.graphlab_backend.controller;

import com.graphlab.graphlab_backend.dto.GraphAnalysisDto;
import com.graphlab.graphlab_backend.dto.GraphDto;
import com.graphlab.graphlab_backend.service.AnalysisService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * Analyse de graphes.
 * <ul>
 *   <li>{@code GET  /api/graphs/{id}/analysis} : graphe sauvegardé ;</li>
 *   <li>{@code POST /api/analysis} : graphe envoyé dans le corps (non sauvegardé).</li>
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

    @GetMapping("/graphs/{id}/analysis")
    public GraphAnalysisDto analyzeSaved(@PathVariable Long id) {
        return service.analyzeSaved(id);
    }

    @PostMapping("/analysis")
    public GraphAnalysisDto analyzeDraft(@Valid @RequestBody GraphDto body) {
        return service.analyzeDraft(body);
    }
}