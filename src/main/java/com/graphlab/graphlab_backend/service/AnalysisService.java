package com.graphlab.graphlab_backend.service;

import com.graphlab.graphlab_backend.analysis.GraphAnalyzer;
import com.graphlab.graphlab_backend.analysis.GraphExplorer;
import com.graphlab.graphlab_backend.analysis.pseudocode.GraphDescriber;
import com.graphlab.graphlab_backend.dto.ComponentsDto;
import com.graphlab.graphlab_backend.dto.GraphAnalysisDto;
import com.graphlab.graphlab_backend.dto.GraphDto;
import com.graphlab.graphlab_backend.dto.GraphPseudoCodeDto;
import com.graphlab.graphlab_backend.dto.NodeRefDto;
import com.graphlab.graphlab_backend.dto.PathDto;
import org.springframework.stereotype.Service;

import java.util.List;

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

    public List<NodeRefDto> neighbours(Long graphId, Long nodeId) {
        return GraphExplorer.neighbours(graphService.findById(graphId), nodeId);
    }

    public PathDto shortestPath(Long graphId, Long from, Long to) {
        return GraphExplorer.shortestPath(graphService.findById(graphId), from, to);
    }

    public ComponentsDto components(Long graphId) {
        return GraphExplorer.components(graphService.findById(graphId));
    }

    /** Pseudo-code d'un graphe sauvegardé. */
    public GraphPseudoCodeDto describeSaved(Long graphId) {
        return GraphDescriber.describe(graphService.findById(graphId));
    }

    /** Pseudo-code d'un graphe reçu tel quel (brouillon du front, non sauvegardé). */
    public GraphPseudoCodeDto describeDraft(GraphDto graph) {
        return GraphDescriber.describe(graph);
    }
}