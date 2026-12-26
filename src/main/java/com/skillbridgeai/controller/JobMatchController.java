package com.skillbridgeai.controller;

import com.skillbridgeai.entity.Job;
import com.skillbridgeai.entity.JobMatch;
import com.skillbridgeai.entity.StudentProfile;
import com.skillbridgeai.entity.User;
import com.skillbridgeai.repository.JobRepository;
import com.skillbridgeai.repository.StudentProfileRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
public class JobMatchController {

    private final JobRepository jobRepository;
    private final StudentProfileRepository studentProfileRepository;

    public JobMatchController(JobRepository jobRepository,
                              StudentProfileRepository studentProfileRepository) {
        this.jobRepository = jobRepository;
        this.studentProfileRepository = studentProfileRepository;
    }

    @GetMapping("/job-match")
    public String jobMatch(HttpSession session, Model model) {

        User user = (User) session.getAttribute("loggedUser");

        if (user == null) {
            return "redirect:/login";
        }

        StudentProfile profile = studentProfileRepository.findByUserId(user.getId());

        if (profile == null || profile.getSkills() == null || profile.getSkills().isEmpty()) {
            model.addAttribute("matches", new ArrayList<>());
            model.addAttribute("message", "Please update your skills first.");
            return "job-match";
        }

        String[] studentSkills = profile.getSkills().split(",");

        List<Job> jobs = jobRepository.findAll();

        List<JobMatch> matches = new ArrayList<>();

        for (Job job : jobs) {

            int total = 0;
            int matched = 0;

            if (job.getRequiredSkills() != null && !job.getRequiredSkills().isEmpty()) {

                String[] requiredSkills = job.getRequiredSkills().split(",");

                total = requiredSkills.length;

                for (String required : requiredSkills) {

                    for (String student : studentSkills) {

                        if (required.trim().equalsIgnoreCase(student.trim())) {
                            matched++;
                            break;
                        }
                    }
                }
            }

            JobMatch jm = new JobMatch();
            jm.setJob(job);

            if (total > 0) {
                jm.setPercentage((matched * 100) / total);
            } else {
                jm.setPercentage(0);
            }

            matches.add(jm);
        }

        model.addAttribute("matches", matches);

        return "job-match";
    }
}