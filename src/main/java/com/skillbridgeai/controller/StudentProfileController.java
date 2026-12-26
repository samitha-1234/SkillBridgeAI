package com.skillbridgeai.controller;

import com.skillbridgeai.entity.StudentProfile;
import com.skillbridgeai.entity.User;
import com.skillbridgeai.repository.StudentProfileRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class StudentProfileController {
    private final StudentProfileRepository studentProfileRepository;
    public StudentProfileController(StudentProfileRepository repository) { this.studentProfileRepository = repository; }

    @GetMapping("/profile")
    public String editProfile(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) return "redirect:/login";
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId());
        model.addAttribute("profile", profile == null ? new StudentProfile() : profile);
        return "profile";
    }

    @PostMapping("/save-profile")
    public String saveProfile(StudentProfile submitted, HttpSession session, RedirectAttributes redirect) {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) return "redirect:/login";
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId());
        if (profile == null) profile = new StudentProfile();
        profile.setCollege(submitted.getCollege());
        profile.setBranch(submitted.getBranch());
        profile.setYear(submitted.getYear());
        profile.setSkills(submitted.getSkills());
        profile.setCareerGoal(submitted.getCareerGoal());
        profile.setUser(user);
        studentProfileRepository.save(profile);
        redirect.addFlashAttribute("success", "Profile saved successfully. Your course recommendations are now updated.");
        return "redirect:/student-dashboard";
    }

    @GetMapping("/view-profile")
    public String viewProfile(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) return "redirect:/login";
        model.addAttribute("profile", studentProfileRepository.findByUserId(user.getId()));
        return "view-profile";
    }
}
