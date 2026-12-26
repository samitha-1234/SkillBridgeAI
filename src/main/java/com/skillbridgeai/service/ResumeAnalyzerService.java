package com.skillbridgeai.service;

import com.skillbridgeai.entity.StudentProfile;
import org.springframework.stereotype.Service;

@Service
public class ResumeAnalyzerService {

    public int calculateScore(StudentProfile profile) {

        int score = 50;

        if (profile.getSkills() != null && !profile.getSkills().isBlank())
            score += 20;

        if (profile.getCareerGoal() != null && !profile.getCareerGoal().isBlank())
            score += 10;

        if (profile.getCollege() != null && !profile.getCollege().isBlank())
            score += 10;

        if (profile.getBranch() != null && !profile.getBranch().isBlank())
            score += 10;

        return Math.min(score, 100);
    }

    public String generateSuggestions(StudentProfile profile) {

        StringBuilder sb = new StringBuilder();

        if (profile.getSkills() == null || profile.getSkills().isBlank())
            sb.append("• Add technical skills<br>");

        if (profile.getCareerGoal() == null || profile.getCareerGoal().isBlank())
            sb.append("• Add career objective<br>");

        if (profile.getCollege() == null || profile.getCollege().isBlank())
            sb.append("• Add college information<br>");

        if (profile.getBranch() == null || profile.getBranch().isBlank())
            sb.append("• Add branch information<br>");

        if (sb.length() == 0)
            sb.append("Excellent Resume! Keep adding projects and certifications.");

        return sb.toString();
    }

}