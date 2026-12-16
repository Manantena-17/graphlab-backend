package com.graphlab.graphlab_backend.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "graphs")
public class Graph {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private boolean directed = true;

    @OneToMany(
            mappedBy = "graph",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<Node> nodes = new ArrayList<>();

    @OneToMany(
            mappedBy = "graph",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<Edge> edges = new ArrayList<>();

    public Graph() {}

    public Graph(String name, boolean directed) {
        this.name = name;
        this.directed = directed;
    }

    public void addNode(Node node) {
        nodes.add(node);
        node.setGraph(this);
    }

    public void addEdge(Edge edge) {
        edges.add(edge);
        edge.setGraph(this);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isDirected() {
        return directed;
    }

    public List<Node> getNodes() {
        return nodes;
    }

    public List<Edge> getEdges() {
        return edges;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDirected(boolean directed) {
        this.directed = directed;
    }
}