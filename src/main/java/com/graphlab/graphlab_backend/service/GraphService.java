package com.graphlab.graphlab_backend.service;

import com.graphlab.graphlab_backend.dto.GraphDto;
import com.graphlab.graphlab_backend.dto.GraphDto.EdgeDto;
import com.graphlab.graphlab_backend.dto.GraphDto.NodeDto;
import com.graphlab.graphlab_backend.dto.GraphSummaryDto;
import com.graphlab.graphlab_backend.model.Edge;
import com.graphlab.graphlab_backend.model.Graph;
import com.graphlab.graphlab_backend.model.Node;
import com.graphlab.graphlab_backend.repository.GraphRepository;
import com.graphlab.graphlab_backend.validation.GraphValidator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GraphService {

    private final GraphRepository graphRepository;

    public GraphService(GraphRepository graphRepository) {
        this.graphRepository = graphRepository;
    }

    @Transactional(readOnly = true)
    public List<GraphSummaryDto> findAll() {
        return graphRepository.findAll().stream()
                .map(g -> new GraphSummaryDto(
                        g.getId(), g.getName(), g.isDirected(),
                        g.getNodes().size(), g.getEdges().size()))
                .toList();
    }

    @Transactional(readOnly = true)
    public GraphDto findById(Long id) {
        return toDto(getOrThrow(id));
    }

    @Transactional
    public GraphDto create(GraphDto request) {
        GraphValidator.validate(request);
        Graph graph = new Graph(request.name().trim(), request.directed());
        fill(graph, request);
        return toDto(graphRepository.saveAndFlush(graph));
    }

    @Transactional
    public GraphDto update(Long id, GraphDto request) {
        GraphValidator.validate(request);
        Graph graph = getOrThrow(id);
        graph.setName(request.name().trim());
        graph.setDirected(request.directed());
        clearContent(graph);
        fill(graph, request);
        return toDto(graphRepository.saveAndFlush(graph));
    }

    @Transactional
    public void delete(Long id) {
        Graph graph = getOrThrow(id);
        clearContent(graph);
        graphRepository.delete(graph);
    }

    /* ------------------------------ Utilitaires ------------------------------ */

    private Graph getOrThrow(Long id) {
        return graphRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Graphe introuvable."));
    }

    /**
     * Supprime les arêtes AVANT les sommets : une arête référence ses sommets
     * par clé étrangère, l'ordre des suppressions compte.
     */
    private void clearContent(Graph graph) {
        graph.getEdges().clear();
        graphRepository.flush();
        graph.getNodes().clear();
        graphRepository.flush();
    }

    /**
     * Remplit le graphe à partir du DTO. Le DTO a déjà été validé par
     * {@link GraphValidator} : les références entre arêtes et sommets sont cohérentes.
     */
    private void fill(Graph graph, GraphDto request) {
        Map<Long, Node> nodesByClientId = new HashMap<>();

        for (NodeDto dto : nullSafe(request.nodes())) {
            Node node = new Node(dto.label().trim(), dto.x(), dto.y());
            graph.addNode(node);
            nodesByClientId.put(dto.id(), node);
        }

        for (EdgeDto dto : nullSafe(request.edges())) {
            double weight = dto.weight() != null ? dto.weight() : 1.0;
            graph.addEdge(new Edge(nodesByClientId.get(dto.source()), nodesByClientId.get(dto.target()), weight));
        }
    }

    private GraphDto toDto(Graph graph) {
        List<NodeDto> nodes = graph.getNodes().stream()
                .map(n -> new NodeDto(n.getId(), n.getLabel(), n.getX(), n.getY()))
                .toList();
        List<EdgeDto> edges = graph.getEdges().stream()
                .map(e -> new EdgeDto(e.getId(), e.getSource().getId(), e.getTarget().getId(), e.getWeight()))
                .toList();
        return new GraphDto(graph.getId(), graph.getName(), graph.isDirected(), nodes, edges);
    }

    private static <T> List<T> nullSafe(List<T> list) {
        return list == null ? List.of() : list;
    }
}