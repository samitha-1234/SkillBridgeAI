package com.skillbridgeai.repository;

import com.skillbridgeai.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {

}