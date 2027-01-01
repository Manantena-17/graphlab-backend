package com.graphlab.graphlab_backend.dto;

import java.util.List;

/** Pseudo-code complet d'un graphe : comment le construire, puis ses listes d'adjacence. */
public record GraphPseudoCodeDto(List<PseudoCodeLineDto> lines) {}