package com.skillbridgeai.controller;

import com.skillbridgeai.entity.Course;
import com.skillbridgeai.entity.Enrollment;
import com.skillbridgeai.entity.User;

import com.skillbridgeai.repository.CourseRepository;
import com.skillbridgeai.repository.EnrollmentRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class EnrollmentController {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;

    public EnrollmentController(
            EnrollmentRepository enrollmentRepository,
            CourseRepository courseRepository
    ) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
    }

    @GetMapping("/enroll/{id}")
    public String enrollCourse(
            @PathVariable Long id,
            HttpSession session
    ) {

        User user = (User) session.getAttribute("loggedUser");

        if (user == null) {
            return "redirect:/login";
        }

        Course course = courseRepository.findById(id).orElse(null);

       if (course != null) {

    boolean alreadyEnrolled =
            enrollmentRepository.existsByUserIdAndCourseId(
                    user.getId(),
                    course.getId()
            );

    if (!alreadyEnrolled) {

        Enrollment enrollment = new Enrollment();

        enrollment.setUser(user);

        enrollment.setCourse(course);

        enrollmentRepository.save(enrollment);
    }
}

        return "redirect:/my-courses";

    }

    @GetMapping("/my-courses")
    public String myCourses(
            HttpSession session,
            Model model
    ) {

        User user = (User) session.getAttribute("loggedUser");

        if (user == null) {
            return "redirect:/login";
        }

        List<Enrollment> enrollments =
                enrollmentRepository.findByUserId(user.getId());

        model.addAttribute("enrollments", enrollments);

        return "my-courses";

    }

}