package com.skillbridgeai.repository;

import com.skillbridgeai.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResumeRepository extends JpaRepository<Resume, Long> {

    Resume findByUserId(Long userId);

}