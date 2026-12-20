package com.graphlab.graphlab_backend.dto;

import java.util.List;

/** Composantes connexes d'un graphe (connexité faible si le graphe est orienté). */
public record ComponentsDto(int count, List<List<NodeRefDto>> components) {}