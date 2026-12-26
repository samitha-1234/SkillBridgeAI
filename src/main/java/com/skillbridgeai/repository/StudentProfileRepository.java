package com.skillbridgeai.repository;


import com.skillbridgeai.entity.StudentProfile;

import org.springframework.data.jpa.repository.JpaRepository;



public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {


    StudentProfile findByUserId(Long userId);


}