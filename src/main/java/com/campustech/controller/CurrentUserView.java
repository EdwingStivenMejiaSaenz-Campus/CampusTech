package com.campustech.controller;

import com.campustech.model.Role;
import com.campustech.repository.UserAccountRepository;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class CurrentUserView {
    private final UserAccountRepository users;

    public CurrentUserView(UserAccountRepository users) {
        this.users = users;
    }

    @ModelAttribute
    public void currentUser(Model model, Authentication authentication) {
        model.addAttribute("displayName", "Usuario");
        model.addAttribute("firstName", "Usuario");
        model.addAttribute("avatarInitial", "U");
        model.addAttribute("roleLabel", "");
        model.addAttribute("role", "");
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            return;
        }
        users.findByEmailIgnoreCase(authentication.getName()).ifPresent(user -> {
            String name = user.getFullName();
            if (name == null || name.isBlank()) name = "Usuario";
            name = name.strip();
            Role role = user.getRole();
            model.addAttribute("me", user);
            model.addAttribute("displayName", name);
            model.addAttribute("firstName", name.split("\\s+", 2)[0]);
            model.addAttribute("avatarInitial", name.substring(0, 1));
            model.addAttribute("role", role.name());
            model.addAttribute("roleLabel", role.getLabel());
        });
    }
}
