
package com.skillbridgeai.controller;

import com.skillbridgeai.entity.User;
import com.skillbridgeai.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class LoginController {

    private final UserRepository userRepository;

    public LoginController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostMapping("/login-user")
    public String loginUser(@RequestParam String email,
                            @RequestParam String password,
                            HttpSession session) {

        // Fixed Admin Login
        if ("admin@gmail.com".equalsIgnoreCase(email.trim())
                && "123".equals(password)) {

            User admin = new User();
            admin.setName("Administrator");
            admin.setEmail("admin@gmail.com");
            admin.setRole("ADMIN");

            session.setAttribute("loggedUser", admin);

            return "redirect:/admin-dashboard";
        }

        // Find registered account
        User user = userRepository.findByEmail(email.trim());

        // Validate credentials
        if (user == null
                || user.getPassword() == null
                || !password.equals(user.getPassword())) {
            return "redirect:/login";
        }

        // Save authenticated user
        session.setAttribute("loggedUser", user);

        // Redirect according to the account's actual role
        String role = user.getRole();

        if ("ADMIN".equalsIgnoreCase(role)) {
            return "redirect:/admin-dashboard";
        }

        if ("STUDENT".equalsIgnoreCase(role)) {
            return "redirect:/student-dashboard";
        }

        // Reject accounts with an unknown role
        session.removeAttribute("loggedUser");
        return "redirect:/login";
    }

    // Logout
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
