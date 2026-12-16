package com.graphlab.graphlab_backend.repository;

import com.graphlab.graphlab_backend.model.Node;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NodeRepository
        extends JpaRepository<Node, Long> {
}