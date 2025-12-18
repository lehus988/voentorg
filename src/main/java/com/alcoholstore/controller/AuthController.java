package com.alcoholstore.controller;

import com.alcoholstore.model.Role;
import com.alcoholstore.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/auth")
    public String authHome() {
        return "login-choice";
    }

    @GetMapping("/login-choice")
    public String loginChoice() {
        return "login-choice";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("roles", Role.values());
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String email,
                           @RequestParam String password,
                           @RequestParam Role role,
                           RedirectAttributes redirectAttributes) {
        try {
            if (role == Role.ADMIN) {
                // Для администратора только проверка пароля
                redirectAttributes.addFlashAttribute("adminMode", true);
                return "redirect:/admin-login";
            } else {
                // Для посетителя - регистрация в БД
                userService.registerVisitor(username, email, password);
                redirectAttributes.addFlashAttribute("message",
                        "Регистрация успешна! Теперь вы можете войти.");
                return "redirect:/visitor-login";
            }
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }
    }

    @GetMapping("/admin-login")
    public String adminLoginPage() {
        return "admin-login";
    }

    @GetMapping("/visitor-login")
    public String visitorLoginPage() {
        return "visitor-login";
    }
}