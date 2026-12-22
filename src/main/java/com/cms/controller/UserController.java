package com.cms.controller;

import com.cms.model.User;
import com.cms.service.UserService;
import com.cms.util.UserRole;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String list(Model model) {
        model.addAttribute("users", userService.findAll());
        model.addAttribute("roles", UserRole.values());
        return "users/list";
    }

    @PostMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public String changeRole(@PathVariable Long id,
                             @RequestParam UserRole role,
                             RedirectAttributes ra) {
        userService.findById(id).ifPresent(u -> {
            u.setRole(role);
            userService.save(u);
        });
        ra.addFlashAttribute("success", "Role updated.");
        return "redirect:/users";
    }

    @GetMapping("/profile")
    public String profile(org.springframework.security.core.Authentication auth, Model model) {
        User user = userService.findByEmail(auth.getName()).orElseThrow();
        model.addAttribute("user", user);
        return "users/profile";
    }
}
