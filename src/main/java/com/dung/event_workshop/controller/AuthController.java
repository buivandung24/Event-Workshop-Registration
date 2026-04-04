package com.dung.event_workshop.controller;

import com.dung.event_workshop.dto.RegisterDto;
import com.dung.event_workshop.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.validation.Valid;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new RegisterDto());
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") RegisterDto dto,
                               BindingResult result, Model model) {

        // Bean Validation lỗi (NotBlank, Size, Email...)
        if (result.hasErrors()) {
            return "auth/register";
        }

        try {
            userService.register(dto);
        } catch (IllegalArgumentException ex) {
            // Lỗi nghiệp vụ: password mismatch, username/email trùng
            model.addAttribute("error", ex.getMessage());
            return "auth/register";
        }

        return "redirect:/login?registered=true";
    }
}