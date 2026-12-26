package com.skillbridgeai.controller;

import com.skillbridgeai.entity.Resume;
import com.skillbridgeai.entity.ResumeAnalysis;
import com.skillbridgeai.entity.User;
import com.skillbridgeai.repository.ResumeAnalysisRepository;
import com.skillbridgeai.repository.ResumeRepository;
import com.skillbridgeai.service.GeminiResumeService;
import com.skillbridgeai.service.PDFResumeService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@Controller
public class ResumeAnalysisController {
    private final ResumeRepository resumeRepository;
    private final ResumeAnalysisRepository resumeAnalysisRepository;
    private final PDFResumeService pdfResumeService;
    private final GeminiResumeService geminiResumeService;

    public ResumeAnalysisController(ResumeRepository resumeRepository, ResumeAnalysisRepository resumeAnalysisRepository,
                                   PDFResumeService pdfResumeService, GeminiResumeService geminiResumeService) {
        this.resumeRepository = resumeRepository;
        this.resumeAnalysisRepository = resumeAnalysisRepository;
        this.pdfResumeService = pdfResumeService;
        this.geminiResumeService = geminiResumeService;
    }

    @GetMapping("/resume-analysis")
    public String analyzeResume(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) return "redirect:/login";
        Resume resume = resumeRepository.findByUserId(user.getId());
        if (resume == null) {
            model.addAttribute("message", "Please upload your resume first.");
            return "resume-analysis";
        }
        String text = pdfResumeService.extractText(resume.getFilePath());
        GeminiResumeService.Analysis result = geminiResumeService.analyze(text);
        ResumeAnalysis analysis = resumeAnalysisRepository.findByUserId(user.getId());
        if (analysis == null) { analysis = new ResumeAnalysis(); analysis.setUser(user); }
        List<String> skills = result.skills();
        analysis.setScore(Math.min(100, skills.size() * 8));
        analysis.setMatchedSkills(String.join(", ", skills));
        analysis.setMissingSkills("Job-specific missing skills are shown on the Resume Job Matches page.");
        analysis.setSuggestions(result.summary());
        resumeAnalysisRepository.save(analysis);
        model.addAttribute("analysis", analysis);
        model.addAttribute("aiPowered", result.aiPowered());
        return "resume-analysis";
    }
}
