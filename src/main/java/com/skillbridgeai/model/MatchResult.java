package com.skillbridgeai.model;

import com.skillbridgeai.entity.Job;
import java.util.List;

public class MatchResult {

    private Job job;
    private int matchPercentage;
    private List<String> matchedSkills;

    public MatchResult(Job job, int matchPercentage, List<String> matchedSkills) {
        this.job = job;
        this.matchPercentage = matchPercentage;
        this.matchedSkills = matchedSkills;
    }

    public Job getJob() {
        return job;
    }

    public int getMatchPercentage() {
        return matchPercentage;
    }

    public List<String> getMatchedSkills() {
        return matchedSkills;
    }
}