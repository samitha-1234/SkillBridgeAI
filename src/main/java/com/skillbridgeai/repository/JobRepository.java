package com.skillbridgeai.repository;

import com.skillbridgeai.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepository extends JpaRepository<Job, Long> {
}