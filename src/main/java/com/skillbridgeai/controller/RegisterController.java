package com.skillbridgeai.controller;

import com.skillbridgeai.entity.User;
import com.skillbridgeai.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class RegisterController {

    private final UserRepository userRepository;

    public RegisterController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
public String registerUser(@ModelAttribute User user, Model model) {

    if (userRepository.findByEmail(user.getEmail()) != null) {
        model.addAttribute("error", "Email is already registered. Please login or use a different email.");
        return "register";
    }

    userRepository.save(user);

    return "redirect:/login";
}
}