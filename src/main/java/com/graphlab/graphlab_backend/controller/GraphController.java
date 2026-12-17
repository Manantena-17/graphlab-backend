package com.graphlab.graphlab_backend.controller;

import com.graphlab.graphlab_backend.dto.GraphDto;
import com.graphlab.graphlab_backend.dto.GraphSummaryDto;
import com.graphlab.graphlab_backend.service.GraphService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST de gestion des graphes.
 * Les erreurs sont converties en JSON par {@code GlobalExceptionHandler}.
 */
@RestController
@RequestMapping("/api/graphs")
@CrossOrigin(origins = "http://localhost:5173")
public class GraphController {

    private final GraphService service;

    public GraphController(GraphService service) {
        this.service = service;
    }

    @GetMapping
    public List<GraphSummaryDto> list() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public GraphDto get(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GraphDto create(@Valid @RequestBody GraphDto body) {
        return service.create(body);
    }

    @PutMapping("/{id}")
    public GraphDto update(@PathVariable Long id, @Valid @RequestBody GraphDto body) {
        return service.update(id, body);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}