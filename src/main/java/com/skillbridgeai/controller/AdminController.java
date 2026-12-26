package com.skillbridgeai.controller;

import com.skillbridgeai.repository.ApplicationRepository;
import com.skillbridgeai.repository.JobRepository;
import com.skillbridgeai.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;

    public AdminController(UserRepository userRepository,
                           JobRepository jobRepository,
                           ApplicationRepository applicationRepository) {

        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
    }

    @GetMapping("/admin-dashboard")
    public String adminDashboard(Model model) {

        model.addAttribute("students", userRepository.count());

        model.addAttribute("jobs", jobRepository.count());

        model.addAttribute("applications", applicationRepository.count());

        return "admin-dashboard";
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {

        return "admin/dashboard";
    }

}