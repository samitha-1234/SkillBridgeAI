package com.skillbridgeai.service;

import com.skillbridgeai.entity.Course;
import com.skillbridgeai.entity.Skill;
import com.skillbridgeai.entity.StudentProfile;
import com.skillbridgeai.repository.CourseRepository;
import com.skillbridgeai.repository.SkillRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CareerCourseRecommendationService {
    private final CourseRepository courseRepository;
    private final SkillRepository skillRepository;

    private static final Map<String, List<String>> ROLE_SKILLS = Map.ofEntries(
            Map.entry("java developer", List.of("java", "oops", "sql", "spring boot", "rest api", "hibernate", "git")),
            Map.entry("full stack", List.of("java", "spring boot", "sql", "html", "css", "javascript", "react", "rest api", "git")),
            Map.entry("frontend", List.of("html", "css", "javascript", "react", "git")),
            Map.entry("backend", List.of("java", "spring boot", "sql", "rest api", "hibernate", "git")),
            Map.entry("data analyst", List.of("sql", "excel", "python", "pandas", "numpy")),
            Map.entry("python developer", List.of("python", "sql", "oops", "git", "rest api")),
            Map.entry("software tester", List.of("testing", "java", "sql", "selenium", "git")),
            Map.entry("web developer", List.of("html", "css", "javascript", "sql", "rest api"))
    );

    public CareerCourseRecommendationService(CourseRepository courseRepository, SkillRepository skillRepository) {
        this.courseRepository = courseRepository;
        this.skillRepository = skillRepository;
    }

    public RecommendationResult recommend(StudentProfile profile, Long userId) {
        Set<String> current = new TreeSet<>();
        addCsv(current, profile == null ? null : profile.getSkills());
        for (Skill skill : skillRepository.findByUserId(userId)) {
            if (skill.getSkillName() != null) current.add(normalize(skill.getSkillName()));
        }
        String goal = profile == null || profile.getCareerGoal() == null ? "" : profile.getCareerGoal().toLowerCase(Locale.ROOT);
        List<String> targetSkills = ROLE_SKILLS.entrySet().stream()
                .filter(e -> goal.contains(e.getKey()))
                .map(Map.Entry::getValue).findFirst().orElseGet(() -> inferGoalSkills(goal));
        List<String> gaps = targetSkills.stream().filter(s -> !containsEquivalent(current, s)).toList();

        List<CourseRecommendation> recommended = new ArrayList<>();
        for (Course course : courseRepository.findAll()) {
            List<String> covered = split(course.getSkillsCovered());
            List<String> relevant = covered.stream().filter(gaps::contains).toList();
            if (!relevant.isEmpty()) recommended.add(new CourseRecommendation(course, relevant));
        }
        recommended.sort(Comparator.comparingInt((CourseRecommendation r) -> r.getGapSkills().size()).reversed());
        return new RecommendationResult(new ArrayList<>(current), targetSkills, gaps, recommended);
    }

    private List<String> inferGoalSkills(String goal) {
        if (goal.contains("java")) return ROLE_SKILLS.get("java developer");
        if (goal.contains("data")) return ROLE_SKILLS.get("data analyst");
        if (goal.contains("test")) return ROLE_SKILLS.get("software tester");
        if (goal.contains("front")) return ROLE_SKILLS.get("frontend");
        if (goal.contains("back")) return ROLE_SKILLS.get("backend");
        if (goal.contains("web")) return ROLE_SKILLS.get("web developer");
        return List.of("communication", "sql", "git");
    }

    private void addCsv(Set<String> set, String csv) { split(csv).forEach(set::add); }
    private List<String> split(String csv) {
        if (csv == null || csv.isBlank()) return List.of();
        return Arrays.stream(csv.split(",|;" )).map(this::normalize).filter(s -> !s.isBlank()).distinct().toList();
    }
    private String normalize(String value) { return value == null ? "" : value.trim().toLowerCase(Locale.ROOT); }
    private boolean containsEquivalent(Set<String> current, String target) {
        return current.stream().anyMatch(s -> s.equalsIgnoreCase(target) ||
                (target.equals("spring boot") && s.equals("spring")) || (target.equals("oops") && s.contains("object oriented")));
    }

    public static class RecommendationResult {
        private final List<String> currentSkills, targetSkills, missingSkills;
        private final List<CourseRecommendation> courses;
        public RecommendationResult(List<String> currentSkills, List<String> targetSkills, List<String> missingSkills, List<CourseRecommendation> courses) {
            this.currentSkills=currentSkills; this.targetSkills=targetSkills; this.missingSkills=missingSkills; this.courses=courses;
        }
        public List<String> getCurrentSkills(){return currentSkills;} public List<String> getTargetSkills(){return targetSkills;}
        public List<String> getMissingSkills(){return missingSkills;} public List<CourseRecommendation> getCourses(){return courses;}
    }
    public static class CourseRecommendation {
        private final Course course; private final List<String> gapSkills;
        public CourseRecommendation(Course course, List<String> gapSkills){this.course=course;this.gapSkills=gapSkills;}
        public Course getCourse(){return course;} public List<String> getGapSkills(){return gapSkills;}
    }
}
