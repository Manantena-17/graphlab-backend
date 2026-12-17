package com.graphlab.graphlab_backend.service;

import com.graphlab.graphlab_backend.analysis.GraphAnalyzer;
import com.graphlab.graphlab_backend.dto.GraphAnalysisDto;
import com.graphlab.graphlab_backend.dto.GraphDto;
import org.springframework.stereotype.Service;

/** Fait le lien entre l'API et les algorithmes du package {@code analysis}. */
@Service
public class AnalysisService {

    private final GraphService graphService;

    public AnalysisService(GraphService graphService) {
        this.graphService = graphService;
    }

    /** Analyse un graphe sauvegardé en base. */
    public GraphAnalysisDto analyzeSaved(Long id) {
        return GraphAnalyzer.analyze(graphService.findById(id));
    }

    /** Analyse un graphe reçu tel quel (brouillon du front, non sauvegardé). */
    public GraphAnalysisDto analyzeDraft(GraphDto graph) {
        return GraphAnalyzer.analyze(graph);
    }
}