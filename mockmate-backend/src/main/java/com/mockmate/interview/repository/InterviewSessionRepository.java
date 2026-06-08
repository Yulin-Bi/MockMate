package com.mockmate.interview.repository;

import com.mockmate.interview.model.InterviewSession;
import com.mockmate.material.model.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterviewSessionRepository extends JpaRepository<InterviewSession, Long> {
    List<InterviewSession> findAllByOrderByCreatedAtDesc();

    List<InterviewSession> findByResumeMaterialOrJdMaterial(Material resume, Material jd);

    @Modifying
    @Query("UPDATE InterviewSession s SET s.resumeMaterial = null WHERE s.resumeMaterial = :material")
    void nullifyResumeMaterial(Material material);

    @Modifying
    @Query("UPDATE InterviewSession s SET s.jdMaterial = null WHERE s.jdMaterial = :material")
    void nullifyJdMaterial(Material material);
}
