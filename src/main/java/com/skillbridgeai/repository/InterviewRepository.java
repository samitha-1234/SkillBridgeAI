package com.skillbridgeai.repository;

import com.skillbridgeai.entity.Interview;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InterviewRepository extends JpaRepository<Interview, Long> {

    Interview findByApplicationId(Long applicationId);

    java.util.List<Interview> findByApplication_User_IdOrderByInterviewDateAscInterviewTimeAsc(Long userId);

}