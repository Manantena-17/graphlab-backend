package com.graphlab.graphlab_backend.repository;

import com.graphlab.graphlab_backend.model.Edge;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EdgeRepository
        extends JpaRepository<Edge, Long> {
}