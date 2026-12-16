package com.graphlab.graphlab_backend.repository;

import com.graphlab.graphlab_backend.model.Graph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GraphRepository
        extends JpaRepository<Graph, Long> {
}