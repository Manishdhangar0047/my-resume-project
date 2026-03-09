package com.example.airesumepro;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CandidateRepository extends JpaRepository<CandidateRecord, Long> {
    List<CandidateRecord> findAllByOrderByScoreDesc();
    // No extra code needed! JpaRepository provides save(), findAll(), and deleteById().
}