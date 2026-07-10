package com.example.todoapp.controller;

import com.example.todoapp.service.UserService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("registerForm")) {
            model.addAttribute("registerForm", new RegisterForm());
        }
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute RegisterForm registerForm, Model model) {
        if (registerForm.getUsername() == null || registerForm.getUsername().isBlank()
                || registerForm.getPassword() == null || registerForm.getPassword().length() < 4) {
            model.addAttribute("error", "Username is required and password must be at least 4 characters");
            model.addAttribute("registerForm", registerForm);
            return "register";
        }

        try {
            userService.registerUser(registerForm.getUsername().trim(), registerForm.getPassword());
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("registerForm", registerForm);
            return "register";
        }

        return "redirect:/login?registered";
    }

    public static class RegisterForm {
        @NotBlank
        private String username;

        @Size(min = 4)
        private String password;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
