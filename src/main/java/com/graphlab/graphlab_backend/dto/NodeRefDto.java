package com.graphlab.graphlab_backend.dto;

/** Référence légère à un sommet (identifiant + libellé). */
public record NodeRefDto(Long id, String label) {}