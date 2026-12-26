package com.skillbridgeai.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "student_profiles")
public class StudentProfile {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;



    private String college;


    private String branch;


    @Column(name = "student_year")
    private String year;


    private String skills;


    private String careerGoal;



    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;



    public StudentProfile() {

    }



    public Long getId() {

        return id;

    }


    public void setId(Long id) {

        this.id = id;

    }



    public String getCollege() {

        return college;

    }


    public void setCollege(String college) {

        this.college = college;

    }



    public String getBranch() {

        return branch;

    }


    public void setBranch(String branch) {

        this.branch = branch;

    }



    public String getYear() {

        return year;

    }


    public void setYear(String year) {

        this.year = year;

    }



    public String getSkills() {

        return skills;

    }


    public void setSkills(String skills) {

        this.skills = skills;

    }



    public String getCareerGoal() {

        return careerGoal;

    }


    public void setCareerGoal(String careerGoal) {

        this.careerGoal = careerGoal;

    }



    public User getUser() {

        return user;

    }


    public void setUser(User user) {

        this.user = user;

    }

}