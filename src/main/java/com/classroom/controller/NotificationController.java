package com.classroom.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.classroom.entity.Notification;
import com.classroom.entity.User;
import com.classroom.service.NotificationService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public String notifications(@SessionAttribute(value = "loggedUser", required = false) User user,
                                Model model) {
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("notifications", notificationService.getNotifications(user.getId()));
        return "notifications";
    }

    @PostMapping("/read-all")
    public String markAllRead(@SessionAttribute(value = "loggedUser", required = false) User user,
                              RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }
        notificationService.markAllRead(user.getId());
        redirect.addFlashAttribute("success", "All notifications marked as read.");
        return "redirect:/notifications";
    }

    @GetMapping("/open/{id}")
    public String open(@PathVariable("id") Integer id,
                       @SessionAttribute(value = "loggedUser", required = false) User user,
                       RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }

        Notification notification = notificationService.open(id, user.getId());
        if (notification == null) {
            redirect.addFlashAttribute("error", "Notification not found.");
            return "redirect:/notifications";
        }

        String link = notification.getLink();
        if (link != null && link.startsWith("/") && !link.startsWith("//")) {
            return "redirect:" + link;
        }
        return "redirect:/notifications";
    }
}
