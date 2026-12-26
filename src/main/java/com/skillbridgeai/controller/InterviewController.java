package com.skillbridgeai.controller;

import com.skillbridgeai.entity.Application;
import com.skillbridgeai.entity.Interview;
import com.skillbridgeai.repository.ApplicationRepository;
import com.skillbridgeai.repository.InterviewRepository;
import com.skillbridgeai.service.EmailService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import com.skillbridgeai.entity.User;

@Controller
public class InterviewController {

    private final InterviewRepository interviewRepository;
    private final ApplicationRepository applicationRepository;
    private final EmailService emailService;

    public InterviewController(
            InterviewRepository interviewRepository,
            ApplicationRepository applicationRepository,
            EmailService emailService) {

        this.interviewRepository = interviewRepository;
        this.applicationRepository = applicationRepository;
        this.emailService = emailService;
    }

    @GetMapping("/schedule-interview/{id}")
    public String scheduleInterviewPage(
            @PathVariable Long id,
            Model model) {

        Application application = applicationRepository.findById(id).orElse(null);

        if (application == null) {
            return "redirect:/admin/applications";
        }

        model.addAttribute("application", application);
        model.addAttribute("interview", new Interview());

        return "schedule-interview";
    }

    @PostMapping("/save-interview/{id}")
    public String saveInterview(
            @PathVariable Long id,
            @ModelAttribute Interview interview) {

        Application application = applicationRepository.findById(id).orElse(null);

        if (application == null) {
            return "redirect:/admin/applications";
        }

        // Update an existing interview for this application instead of creating
        // a second row for the same application.
        Interview savedInterview = interviewRepository.findByApplicationId(id);
        if (savedInterview == null) {
            savedInterview = new Interview();
        }
        savedInterview.setApplication(application);
        savedInterview.setInterviewDate(interview.getInterviewDate());
        savedInterview.setInterviewTime(interview.getInterviewTime());
        savedInterview.setMode(interview.getMode());
        savedInterview.setMeetingLink(interview.getMeetingLink());
        savedInterview.setInterviewer(interview.getInterviewer());

        interviewRepository.save(savedInterview);

        application.setStatus("Interview Scheduled");
        applicationRepository.save(application);

        emailService.sendEmail(
                application.getUser().getEmail(),
                "Interview Scheduled - SkillBridgeAI",
                "Hello " + application.getUser().getName()
                        + ",\n\nYour interview has been scheduled."
                        + "\n\nJob : " + application.getJob().getTitle()
                        + "\nCompany : " + application.getJob().getCompany()
                        + "\nDate : " + savedInterview.getInterviewDate()
                        + "\nTime : " + savedInterview.getInterviewTime()
                        + "\nMode : " + savedInterview.getMode()
                        + "\nMeeting Link : " + savedInterview.getMeetingLink()
                        + "\nInterviewer : " + savedInterview.getInterviewer()
                        + "\n\nBest of Luck!"
        );

        return "redirect:/admin/applications";
    }

    @GetMapping("/my-interviews")
    public String myInterviews(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) {
            return "redirect:/login";
        }
        if (!"STUDENT".equalsIgnoreCase(user.getRole())) {
            return "redirect:/admin-dashboard";
        }

        model.addAttribute("interviews",
                interviewRepository.findByApplication_User_IdOrderByInterviewDateAscInterviewTimeAsc(user.getId()));
        return "my-interviews";
    }
}