package com.skillbridgeai.controller;

import com.skillbridgeai.entity.Course;
import com.skillbridgeai.entity.StudentProfile;
import com.skillbridgeai.entity.User;
import com.skillbridgeai.repository.CourseRepository;
import com.skillbridgeai.repository.StudentProfileRepository;
import com.skillbridgeai.service.CareerCourseRecommendationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CourseController {
    private final CourseRepository courseRepository;
    private final StudentProfileRepository profileRepository;
    private final CareerCourseRecommendationService recommendationService;

    public CourseController(CourseRepository courseRepository, StudentProfileRepository profileRepository,
                            CareerCourseRecommendationService recommendationService) {
        this.courseRepository = courseRepository;
        this.profileRepository = profileRepository;
        this.recommendationService = recommendationService;
    }

    @GetMapping("/courses")
    public String courses(Model model) {
        seedCourses();
        model.addAttribute("courses", courseRepository.findAll());
        return "courses";
    }

    @GetMapping("/course-recommendations")
    public String courseRecommendations(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) return "redirect:/login";
        seedCourses();
        StudentProfile profile = profileRepository.findByUserId(user.getId());
        if (profile == null) {
            model.addAttribute("message", "Complete your student profile and add your career goal to receive course recommendations.");
            return "course-recommendations";
        }
        model.addAttribute("careerGoal", profile.getCareerGoal());
        model.addAttribute("result", recommendationService.recommend(profile, user.getId()));
        return "course-recommendations";
    }

    private void seedCourses() {
        if (courseRepository.count() == 0) {
            save("Java Programming", "Core Java, OOP concepts and problem solving.", "6 Weeks", "Beginner", "java, oops");
            save("Spring Boot and REST APIs", "Build backend applications and RESTful services.", "6 Weeks", "Intermediate", "spring boot, rest api, java, hibernate");
            save("SQL and Database Fundamentals", "Learn SQL queries, joins and relational database concepts.", "4 Weeks", "Beginner", "sql, mysql");
            save("Frontend Development", "Build responsive interfaces using HTML, CSS and JavaScript.", "6 Weeks", "Beginner", "html, css, javascript");
            save("React JS", "Build component-based frontend applications.", "4 Weeks", "Intermediate", "react, javascript, html, css");
            save("Git and GitHub", "Version control and collaborative development workflows.", "2 Weeks", "Beginner", "git, github");
            save("Python for Data Analysis", "Python fundamentals, NumPy and pandas.", "6 Weeks", "Beginner", "python, numpy, pandas");
            save("Software Testing Basics", "Test cases, test design and Selenium introduction.", "4 Weeks", "Beginner", "testing, selenium, java");
        } else {
            // Add skill tags to older rows created by the original version of the application.
            for (Course c : courseRepository.findAll()) {
                if (c.getSkillsCovered() == null || c.getSkillsCovered().isBlank()) {
                    String name = c.getCourseName() == null ? "" : c.getCourseName().toLowerCase();
                    if (name.contains("java full")) c.setSkillsCovered("java, oops, spring boot, sql, html, css");
                    else if (name.contains("spring")) c.setSkillsCovered("spring boot, rest api, java, hibernate");
                    else if (name.contains("react")) c.setSkillsCovered("react, javascript, html, css");
                    else if (name.contains("sql")) c.setSkillsCovered("sql, mysql");
                    courseRepository.save(c);
                }
            }
        }
    }
    private void save(String name, String description, String duration, String level, String skills) {
        Course c = new Course(name, description, duration, level);
        c.setSkillsCovered(skills);
        courseRepository.save(c);
    }
}
