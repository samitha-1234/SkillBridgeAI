package com.skillbridgeai.controller;

import com.skillbridgeai.entity.Application;
import com.skillbridgeai.repository.ApplicationRepository;
import com.skillbridgeai.service.EmailService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AdminApplicationController {

    private final ApplicationRepository applicationRepository;
    private final EmailService emailService;


    public AdminApplicationController(
            ApplicationRepository applicationRepository,
            EmailService emailService) {

        this.applicationRepository = applicationRepository;
        this.emailService = emailService;
    }


    @GetMapping("/admin/applications")
    public String viewApplications(Model model) {

        model.addAttribute("applications",
                applicationRepository.findAll());

        return "admin-applications";
    }


    @PostMapping("/update-status/{id}")
    public String updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {


        Application application =
                applicationRepository.findById(id).orElse(null);


        if(application != null) {


            application.setStatus(status);

            applicationRepository.save(application);


            // Send Email Notification

            emailService.sendEmail(

                    application.getUser().getEmail(),

                    "SkillBridgeAI Application Update",

                    "Hello "
                    + application.getUser().getName()
                    + ",\n\nYour application status has been updated.\n\n"
                    + "Job: "
                    + application.getJob().getTitle()
                    + "\nCompany: "
                    + application.getJob().getCompany()
                    + "\nStatus: "
                    + application.getStatus()
                    + "\n\nLogin to SkillBridgeAI for more details."

            );

        }


        return "redirect:/admin/applications";
    }

}