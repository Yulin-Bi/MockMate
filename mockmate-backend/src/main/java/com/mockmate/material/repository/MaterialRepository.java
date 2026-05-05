package com.mockmate.material.repository;

import com.mockmate.material.model.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialRepository extends JpaRepository<Material, Long> {
    List<Material> findByTypeOrderByCreatedAtDesc(String type);
    List<Material> findAllByOrderByCreatedAtDesc();
}
