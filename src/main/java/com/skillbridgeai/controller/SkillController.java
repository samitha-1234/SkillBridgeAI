package com.skillbridgeai.controller;

import com.skillbridgeai.entity.Skill;
import com.skillbridgeai.entity.User;
import com.skillbridgeai.repository.SkillRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class SkillController {

    private final SkillRepository skillRepository;

    public SkillController(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @GetMapping("/skills")
    public String skillsPage(Model model, HttpSession session) {

        User user = (User) session.getAttribute("loggedUser");

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("skill", new Skill());
        model.addAttribute("skills", skillRepository.findByUserId(user.getId()));

        return "skills";
    }

    @PostMapping("/save-skill")
    public String saveSkill(@ModelAttribute Skill skill,
                            HttpSession session) {

        User user = (User) session.getAttribute("loggedUser");

        skill.setUser(user);

        skillRepository.save(skill);

        return "redirect:/skills";
    }

}