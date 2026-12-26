package com.skillbridgeai.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String courseName;

    private String description;

    private String duration;

    private String level;

    @Column(length = 1000)
    private String skillsCovered;


    public Course() {

    }


    public Course(String courseName, String description, String duration, String level) {

        this.courseName = courseName;
        this.description = description;
        this.duration = duration;
        this.level = level;

    }


    public Long getId() {

        return id;

    }


    public void setId(Long id) {

        this.id = id;

    }


    public String getCourseName() {

        return courseName;

    }


    public void setCourseName(String courseName) {

        this.courseName = courseName;

    }


    public String getDescription() {

        return description;

    }


    public void setDescription(String description) {

        this.description = description;

    }


    public String getDuration() {

        return duration;

    }


    public void setDuration(String duration) {

        this.duration = duration;

    }


    public String getSkillsCovered() { return skillsCovered; }

    public void setSkillsCovered(String skillsCovered) { this.skillsCovered = skillsCovered; }

    public String getLevel() {

        return level;

    }


    public void setLevel(String level) {

        this.level = level;

    }

}