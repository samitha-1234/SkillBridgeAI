package com.skillbridgeai.controller;

import com.skillbridgeai.entity.Job;
import com.skillbridgeai.entity.Resume;
import com.skillbridgeai.entity.User;
import com.skillbridgeai.model.ResumeJobMatch;
import com.skillbridgeai.repository.JobRepository;
import com.skillbridgeai.repository.ResumeRepository;
import com.skillbridgeai.service.GeminiResumeService;
import com.skillbridgeai.service.PDFResumeService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.*;
import java.util.stream.Collectors;

@Controller
public class AIJobMatchController {
    private final JobRepository jobRepository;
    private final ResumeRepository resumeRepository;
    private final PDFResumeService pdfResumeService;
    private final GeminiResumeService geminiResumeService;

    public AIJobMatchController(JobRepository jobRepository, ResumeRepository resumeRepository,
                                PDFResumeService pdfResumeService, GeminiResumeService geminiResumeService) {
        this.jobRepository = jobRepository;
        this.resumeRepository = resumeRepository;
        this.pdfResumeService = pdfResumeService;
        this.geminiResumeService = geminiResumeService;
    }

    @GetMapping("/job-matches")
    public String jobMatches(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) return "redirect:/login";

        Resume resume = resumeRepository.findByUserId(user.getId());
        if (resume == null) {
            model.addAttribute("message", "Upload your PDF resume first to receive resume-based job matches.");
            return "job-matches";
        }
        String resumeText = pdfResumeService.extractText(resume.getFilePath());
        if (resumeText.isBlank()) {
            model.addAttribute("message", "We could not read text from this PDF. Please upload a text-based PDF resume.");
            return "job-matches";
        }

        GeminiResumeService.Analysis analysis = geminiResumeService.analyze(resumeText);
        Set<String> resumeSkills = analysis.skills().stream().map(s -> s.toLowerCase(Locale.ROOT).trim()).collect(Collectors.toSet());
        List<ResumeJobMatch> results = new ArrayList<>();
        for (Job job : jobRepository.findAll()) {
            List<String> required = splitSkills(job.getRequiredSkills());
            if (required.isEmpty()) continue;
            List<String> matched = required.stream().filter(s -> resumeSkills.contains(s.toLowerCase(Locale.ROOT))).toList();
            List<String> missing = required.stream().filter(s -> !resumeSkills.contains(s.toLowerCase(Locale.ROOT))).toList();
            int score = Math.round((matched.size() * 100f) / required.size());
            String explanation = matched.isEmpty()
                    ? "Your extracted resume skills do not currently match the listed required skills."
                    : "Your resume contains " + matched.size() + " of " + required.size() + " listed required skills.";
            results.add(new ResumeJobMatch(job, score, matched, missing, explanation));
        }
        results.sort(Comparator.comparingInt(ResumeJobMatch::getMatchPercentage).reversed());
        model.addAttribute("matches", results);
        model.addAttribute("resumeSkills", analysis.skills());
        model.addAttribute("analysisSummary", analysis.summary());
        model.addAttribute("aiPowered", analysis.aiPowered());
        return "job-matches";
    }

    private List<String> splitSkills(String csv) {
        if (csv == null || csv.isBlank()) return List.of();
        return Arrays.stream(csv.split(",|;" )).map(String::trim).filter(s -> !s.isBlank()).distinct().toList();
    }
}
