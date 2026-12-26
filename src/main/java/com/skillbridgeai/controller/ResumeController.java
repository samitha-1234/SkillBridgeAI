package com.skillbridgeai.controller;

import com.skillbridgeai.entity.Resume;
import com.skillbridgeai.entity.User;
import com.skillbridgeai.repository.ResumeRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@Controller
public class ResumeController {

    private final ResumeRepository resumeRepository;

    public ResumeController(ResumeRepository resumeRepository) {
        this.resumeRepository = resumeRepository;
    }

    @GetMapping("/upload-resume")
    public String uploadResumePage(HttpSession session) {

        User user = (User) session.getAttribute("loggedUser");

        if (user == null) {
            return "redirect:/login";
        }

        return "upload-resume";
    }

    @PostMapping("/upload-resume")
    public String uploadResume(
            @RequestParam("resume") MultipartFile file,
            HttpSession session,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirect
    ) throws IOException {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) return "redirect:/login";
        if (file.isEmpty() || file.getOriginalFilename() == null ||
                !file.getOriginalFilename().toLowerCase(java.util.Locale.ROOT).endsWith(".pdf") ||
                (file.getContentType() != null && !file.getContentType().equalsIgnoreCase("application/pdf"))) {
            redirect.addFlashAttribute("uploadError", "Please select a valid PDF resume.");
            return "redirect:/upload-resume";
        }
        String uploadDir = System.getProperty("user.dir") + File.separator + "uploads";
        File directory = new File(uploadDir);
        if (!directory.exists() && !directory.mkdirs()) {
            redirect.addFlashAttribute("uploadError", "Unable to create the resume upload folder.");
            return "redirect:/upload-resume";
        }
        String fileName = user.getId() + "_" + java.util.UUID.randomUUID() + ".pdf";
        File destination = new File(directory, fileName);
        file.transferTo(destination);
        Resume resume = resumeRepository.findByUserId(user.getId());
        if (resume == null) { resume = new Resume(); resume.setUser(user); }
        resume.setFileName(file.getOriginalFilename());
        resume.setFilePath(destination.getAbsolutePath());
        resumeRepository.save(resume);
        redirect.addFlashAttribute("success", "Resume uploaded successfully. You can now analyze it and view job matches.");
        return "redirect:/my-resume";
    }

    @GetMapping("/my-resume")
    public String myResume(HttpSession session, Model model) {

        User user = (User) session.getAttribute("loggedUser");

        if (user == null) {
            return "redirect:/login";
        }

        Resume resume = resumeRepository.findByUserId(user.getId());

        model.addAttribute("resume", resume);

        return "my-resume";
    }

}