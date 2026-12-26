package com.skillbridgeai.controller;

import com.skillbridgeai.entity.Job;
import com.skillbridgeai.repository.JobRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class JobController {

    private final JobRepository jobRepository;

    public JobController(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    // ================= STUDENT =================

    @GetMapping("/jobs")
    public String studentJobs(Model model) {

        model.addAttribute("jobs", jobRepository.findAll());

        return "jobs";
    }

    // ================= ADMIN =================

    @GetMapping("/add-job")
    public String addJobPage(Model model) {

        model.addAttribute("job", new Job());

        return "add-job";
    }

    @PostMapping("/save-job")
    public String saveJob(@ModelAttribute Job job) {

        jobRepository.save(job);

        return "redirect:/admin/jobs";
    }

    @GetMapping("/admin/jobs")
    public String adminJobs(Model model) {

        model.addAttribute("jobs", jobRepository.findAll());

        return "admin-jobs";
    }

}