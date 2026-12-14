package com.classroom.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.classroom.entity.User;
import com.classroom.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/settings")
@RequiredArgsConstructor
public class SettingsController {

    private final UserService userService;

    @GetMapping
    public String settings(@SessionAttribute(value = "loggedUser", required = false) User loggedUser, Model model) {
        if (loggedUser == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", userService.getUser(loggedUser.getId()));
        return "settings";
    }

    @PostMapping("/profile")
    public String updateProfile(@SessionAttribute(value = "loggedUser", required = false) User loggedUser,
                                @RequestParam("name") String name,
                                HttpSession session,
                                RedirectAttributes redirect) {
        if (loggedUser == null) {
            return "redirect:/login";
        }
        try {
            User updated = userService.updateProfile(loggedUser.getId(), name);
            session.setAttribute("loggedUser", updated);
            redirect.addFlashAttribute("success", "Profile updated.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/settings";
    }

    @PostMapping("/recovery-email")
    public String updateRecoveryEmail(@SessionAttribute(value = "loggedUser", required = false) User loggedUser,
                                      @RequestParam("recoveryEmail") String recoveryEmail,
                                      @RequestParam("currentPassword") String currentPassword,
                                      HttpSession session,
                                      RedirectAttributes redirect) {
        if (loggedUser == null) {
            return "redirect:/login";
        }
        try {
            User updated = userService.updateRecoveryEmail(
                    loggedUser.getId(), currentPassword, recoveryEmail);
            session.setAttribute("loggedUser", updated);
            redirect.addFlashAttribute("success", "Password recovery email updated.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/settings";
    }

    @PostMapping("/password")
    public String changePassword(@SessionAttribute(value = "loggedUser", required = false) User loggedUser,
                                 @RequestParam("currentPassword") String currentPassword,
                                 @RequestParam("newPassword") String newPassword,
                                 @RequestParam("confirmPassword") String confirmPassword,
                                 RedirectAttributes redirect) {
        if (loggedUser == null) {
            return "redirect:/login";
        }
        if (!newPassword.equals(confirmPassword)) {
            redirect.addFlashAttribute("error", "The new passwords do not match.");
            return "redirect:/settings";
        }
        try {
            userService.changePassword(loggedUser.getId(), currentPassword, newPassword);
            redirect.addFlashAttribute("success", "Password changed. Your new password is stored as a hash.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/settings";
    }
}
