package com.classroom.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.classroom.entity.User;
import com.classroom.service.EmailService;
import com.classroom.service.PasswordResetService;
import com.classroom.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class LoginController {

    public static final String RESET_EMAIL = "passwordResetEmail";
    public static final String RESET_CODE = "passwordResetCode";
    public static final String RESET_EXPIRY = "passwordResetExpiresAt";
    public static final String RESET_VERIFIED = "passwordResetVerified";

    private final UserService userService;
    private final PasswordResetService passwordResetService;
    private final EmailService emailService;

    @GetMapping("/login")
    public String showLoginPage(@RequestParam(value = "registered", required = false) String registered,
                                Model model) {
        if (registered != null) {
            model.addAttribute("success", "Account created. You can log in now.");
        }
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam("email") String email,
                        @RequestParam("password") String password,
                        HttpSession session,
                        Model model) {

        User user = userService.login(email, password);

        if (user == null) {
            model.addAttribute("error", "Wrong email or password.");
            model.addAttribute("email", email);
            return "login";
        }

        session.setAttribute("loggedUser", user);
        return "redirect:/";
    }

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute User user, Model model) {
        try {
            userService.register(user);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
        return "redirect:/login?registered=true";
    }

    @GetMapping("/forgot-password")
    public String showForgotPasswordPage(@RequestParam(value = "email", required = false) String email,
                                         Model model) {
        model.addAttribute("email", email == null ? "" : email);
        return "forgotPassword";
    }

    @PostMapping("/forgot-password")
    public String createResetCode(@RequestParam("email") String email,
                                  HttpSession session,
                                  Model model) {

        String cleanEmail = email == null ? "" : email.trim().toLowerCase();
        model.addAttribute("email", cleanEmail);

        if (!userService.isValidEmail(cleanEmail)) {
            model.addAttribute("error", "Enter a valid email address, such as name@example.com.");
            return "forgotPassword";
        }

        User user = userService.getUserByEmail(cleanEmail);
        if (user == null) {
            // Do not reveal whether an address is registered.
            model.addAttribute("success",
                    "If that email is registered, a 6-digit reset code has been sent to it.");
            return "forgotPassword";
        }

        String destination = user.getRecoveryEmail();
        if (destination == null || destination.trim().isEmpty()) {
            destination = user.getEmail();
        }

        String code = passwordResetService.generateCode();
        try {
            emailService.sendPasswordResetCode(destination, user.getEmail(), code);
        } catch (IllegalStateException e) {
            clearResetSession(session);
            model.addAttribute("error",
                    "We could not send the reset email. Please try again later or contact the site administrator.");
            return "forgotPassword";
        }

        session.setAttribute(RESET_EMAIL, cleanEmail);
        session.setAttribute(RESET_CODE, code);
        session.setAttribute(RESET_EXPIRY, passwordResetService.getExpiryTime());
        session.removeAttribute(RESET_VERIFIED);

        model.addAttribute("success",
                "A 6-digit reset code has been sent to the email address on file for this account.");
        model.addAttribute("codeSent", Boolean.TRUE);
        return "forgotPassword";
    }

    @GetMapping("/reset-password")
    public String showResetPasswordPage(HttpSession session,
                                        Model model,
                                        RedirectAttributes redirect) {

        String storedEmail = (String) session.getAttribute(RESET_EMAIL);
        if (storedEmail == null) {
            redirect.addFlashAttribute("error", "Request a reset code first.");
            return "redirect:/forgot-password";
        }

        model.addAttribute("resetEmail", storedEmail);
        model.addAttribute("code", "");
        return "resetPassword";
    }

    @PostMapping("/reset-password")
    public String verifyResetCode(@RequestParam("email") String email,
                                  @RequestParam("code") String code,
                                  HttpSession session,
                                  Model model,
                                  RedirectAttributes redirect) {

        String cleanEmail = email == null ? "" : email.trim().toLowerCase();
        String cleanCode = code == null ? "" : code.trim();
        String storedEmail = (String) session.getAttribute(RESET_EMAIL);
        String storedCode = (String) session.getAttribute(RESET_CODE);
        Long expiryTime = (Long) session.getAttribute(RESET_EXPIRY);

        model.addAttribute("resetEmail", cleanEmail);
        model.addAttribute("code", cleanCode);

        if (storedEmail == null || storedCode == null || expiryTime == null) {
            model.addAttribute("error", "Request a reset code first.");
            return "resetPassword";
        }
        if (passwordResetService.isExpired(expiryTime)) {
            clearResetSession(session);
            model.addAttribute("error", "The reset code has expired. Please request a new one.");
            return "resetPassword";
        }
        if (!cleanEmail.equals(storedEmail)) {
            model.addAttribute("error", "Use the email address from the reset request.");
            return "resetPassword";
        }
        if (!cleanCode.equals(storedCode)) {
            model.addAttribute("error", "The reset code is wrong.");
            return "resetPassword";
        }

        session.setAttribute(RESET_VERIFIED, Boolean.TRUE);
        redirect.addFlashAttribute("success", "Code verified. You can now set a new password.");
        return "redirect:/new-password";
    }

    @GetMapping("/new-password")
    public String showNewPasswordPage(HttpSession session,
                                      Model model,
                                      RedirectAttributes redirect) {

        String storedEmail = (String) session.getAttribute(RESET_EMAIL);
        Object verified = session.getAttribute(RESET_VERIFIED);
        if (storedEmail == null || storedCodeMissing(session) || !(verified instanceof Boolean) || !((Boolean) verified)) {
            redirect.addFlashAttribute("error", "Enter the correct reset code first.");
            return "redirect:/reset-password";
        }

        model.addAttribute("resetEmail", storedEmail);
        return "newPassword";
    }

    @PostMapping("/new-password")
    public String saveNewPassword(@RequestParam("newPassword") String newPassword,
                                  @RequestParam("confirmPassword") String confirmPassword,
                                  HttpSession session,
                                  Model model,
                                  RedirectAttributes redirect) {

        String storedEmail = (String) session.getAttribute(RESET_EMAIL);
        String storedCode = (String) session.getAttribute(RESET_CODE);
        Long expiryTime = (Long) session.getAttribute(RESET_EXPIRY);
        Object verified = session.getAttribute(RESET_VERIFIED);

        if (storedEmail == null || storedCode == null || expiryTime == null
                || !(verified instanceof Boolean) || !((Boolean) verified)) {
            redirect.addFlashAttribute("error", "Enter the correct reset code first.");
            return "redirect:/reset-password";
        }

        model.addAttribute("resetEmail", storedEmail);

        if (passwordResetService.isExpired(expiryTime)) {
            clearResetSession(session);
            model.addAttribute("error", "The reset code has expired. Please request a new one.");
            return "newPassword";
        }
        if (newPassword == null || !newPassword.matches("\\d{6}")) {
            model.addAttribute("error", "The new password must be exactly 6 digits.");
            return "newPassword";
        }
        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("error", "The new passwords do not match.");
            return "newPassword";
        }

        User user = userService.getUserByEmail(storedEmail);
        if (user == null) {
            clearResetSession(session);
            model.addAttribute("error", "No account was found with that email address.");
            return "newPassword";
        }

        userService.resetPassword(user.getId(), newPassword);
        clearResetSession(session);
        redirect.addFlashAttribute("success", "Password reset. Please log in with your new password.");
        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    public void clearResetSession(HttpSession session) {
        session.removeAttribute(RESET_EMAIL);
        session.removeAttribute(RESET_CODE);
        session.removeAttribute(RESET_EXPIRY);
        session.removeAttribute(RESET_VERIFIED);
    }

    public boolean storedCodeMissing(HttpSession session) {
        return session.getAttribute(RESET_CODE) == null || session.getAttribute(RESET_EXPIRY) == null;
    }
}