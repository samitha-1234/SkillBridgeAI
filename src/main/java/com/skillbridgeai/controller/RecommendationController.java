package com.skillbridgeai.controller;

import com.skillbridgeai.entity.Recommendation;
import com.skillbridgeai.entity.StudentProfile;
import com.skillbridgeai.entity.User;
import com.skillbridgeai.repository.RecommendationRepository;
import com.skillbridgeai.repository.StudentProfileRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RecommendationController {

    private final RecommendationRepository recommendationRepository;
    private final StudentProfileRepository studentProfileRepository;

    public RecommendationController(
            RecommendationRepository recommendationRepository,
            StudentProfileRepository studentProfileRepository) {

        this.recommendationRepository = recommendationRepository;
        this.studentProfileRepository = studentProfileRepository;
    }

    @GetMapping("/recommendations")
    public String recommendations(HttpSession session,
                                  Model model) {

        User user = (User) session.getAttribute("loggedUser");

        if(user == null){
            return "redirect:/login";
        }

        StudentProfile profile =
                studentProfileRepository.findByUserId(user.getId());

        Recommendation recommendation =
                new Recommendation();

        recommendation.setUser(user);

        if(profile != null){

            recommendation.setCareerGoal(
                    profile.getCareerGoal());

            String goal =
                    profile.getCareerGoal().toLowerCase();

            if(goal.contains("java")){

                recommendation.setRecommendedSkills(
                        "Spring Boot, Hibernate, REST API, MySQL, React");

            }
            else if(goal.contains("data")){

                recommendation.setRecommendedSkills(
                        "Python, SQL, Power BI, Excel, Machine Learning");

            }
            else if(goal.contains("ai")){

                recommendation.setRecommendedSkills(
                        "Python, TensorFlow, Deep Learning, NLP");

            }
            else{

                recommendation.setRecommendedSkills(
                        "Java, SQL, Git, Communication Skills");

            }

            recommendationRepository.save(recommendation);

        }

        model.addAttribute(
                "recommendations",
                recommendationRepository.findByUserId(user.getId()));

        return "recommendations";

    }

}