package com.graphlab.graphlab_backend.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "graph_nodes")
public class Node {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String label;

    private Double x;
    private Double y;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "graph_id", nullable = false)
    @JsonIgnore
    private Graph graph;

    public Node() {}

    public Node(String label, Double x, Double y) {
        this.label = label;
        this.x = x;
        this.y = y;
    }

    public Long getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public Double getX() {
        return x;
    }

    public Double getY() {
        return y;
    }

    public Graph getGraph() {
        return graph;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public void setX(Double x) {
        this.x = x;
    }

    public void setY(Double y) {
        this.y = y;
    }

    public void setGraph(Graph graph) {
        this.graph = graph;
    }
}
