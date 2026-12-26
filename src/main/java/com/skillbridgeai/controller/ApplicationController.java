package com.skillbridgeai.controller;

import com.skillbridgeai.entity.Application;
import com.skillbridgeai.entity.Job;
import com.skillbridgeai.entity.User;
import com.skillbridgeai.repository.ApplicationRepository;
import com.skillbridgeai.repository.JobRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class ApplicationController {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;

    public ApplicationController(ApplicationRepository applicationRepository,
                                 JobRepository jobRepository) {
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
    }

    @GetMapping("/apply/{jobId}")
    public String applyJob(@PathVariable Long jobId,
                           HttpSession session) {

        User user = (User) session.getAttribute("loggedUser");

        if (user == null) {
            return "redirect:/login";
        }

        Job job = jobRepository.findById(jobId).orElse(null);

        if (job == null) {
            return "redirect:/jobs";
        }

        Application application = new Application();
        application.setUser(user);
        application.setJob(job);
        application.setStatus("Applied");

        applicationRepository.save(application);

        return "redirect:/my-applications";
    }

    @GetMapping("/my-applications")
    public String myApplications(Model model,
                                 HttpSession session) {

        User user = (User) session.getAttribute("loggedUser");

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("applications",
                applicationRepository.findByUserId(user.getId()));

        return "my-applications";
    }
    @GetMapping("/all-applications")
@ResponseBody
public String allApplications() {

    StringBuilder sb = new StringBuilder();

    for (Application app : applicationRepository.findAll()) {

        sb.append("Application ID : ").append(app.getId()).append("<br>");
        sb.append("Student : ").append(app.getUser().getEmail()).append("<br>");
        sb.append("Job : ").append(app.getJob().getTitle()).append("<br>");
        sb.append("Status : ").append(app.getStatus()).append("<br>");
        sb.append("<hr>");
    }

    return sb.toString();
}
}