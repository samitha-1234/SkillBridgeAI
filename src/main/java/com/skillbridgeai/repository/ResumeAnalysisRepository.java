package com.skillbridgeai.repository;

import com.skillbridgeai.entity.ResumeAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResumeAnalysisRepository extends JpaRepository<ResumeAnalysis, Long> {

    ResumeAnalysis findByUserId(Long userId);

}