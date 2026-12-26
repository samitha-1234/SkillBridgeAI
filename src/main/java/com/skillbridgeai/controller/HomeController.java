package com.skillbridgeai.controller;

import com.skillbridgeai.repository.ApplicationRepository;
import com.skillbridgeai.repository.JobRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;

    public HomeController(JobRepository jobRepository,
                          ApplicationRepository applicationRepository) {
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/student-dashboard")
    public String studentDashboard(Model model) {

        model.addAttribute("jobsCount", jobRepository.count());

        model.addAttribute("applicationsCount", applicationRepository.count());

        return "student-dashboard";
    }


}