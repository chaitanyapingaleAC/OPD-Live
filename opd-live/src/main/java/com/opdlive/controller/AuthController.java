package com.opdlive.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.opdlive.dto.RegisterRequest;
import com.opdlive.service.RegistrationService;

import jakarta.validation.Valid;

// Browser pages: home, login, register, access denied
@Controller
public class AuthController {

    private final RegistrationService registrationService;

    public AuthController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerRequest") RegisterRequest request,
                           BindingResult result) {
        if (result.hasErrors()) {
            return "register";
        }

        try {
            registrationService.registerPatient(request);
        } catch (IllegalArgumentException e) {
            // e.g. duplicate email -> show the message under the email field
            result.rejectValue("email", "duplicate", e.getMessage());
            return "register";
        }

        return "redirect:/login?registered";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "error/access-denied";
    }
}
