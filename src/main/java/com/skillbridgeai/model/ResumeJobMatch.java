package com.skillbridgeai.model;

import com.skillbridgeai.entity.Job;
import java.util.List;

public class ResumeJobMatch {
    private final Job job;
    private final int matchPercentage;
    private final List<String> matchedSkills;
    private final List<String> missingSkills;
    private final String explanation;

    public ResumeJobMatch(Job job, int matchPercentage, List<String> matchedSkills, List<String> missingSkills, String explanation) {
        this.job = job;
        this.matchPercentage = matchPercentage;
        this.matchedSkills = matchedSkills;
        this.missingSkills = missingSkills;
        this.explanation = explanation;
    }
    public Job getJob() { return job; }
    public int getMatchPercentage() { return matchPercentage; }
    public List<String> getMatchedSkills() { return matchedSkills; }
    public List<String> getMissingSkills() { return missingSkills; }
    public String getExplanation() { return explanation; }
}
