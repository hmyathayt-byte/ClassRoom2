package com.classroom.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.classroom.entity.User;
import com.classroom.service.NotificationService;

import lombok.RequiredArgsConstructor;

/**
 * Makes the unread notification count available to the shared navigation.
 */
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAdvice {

    private final NotificationService notificationService;

    @ModelAttribute("unreadNotificationCount")
    public int unreadNotificationCount(HttpSession session) {
        User user = (User) session.getAttribute("loggedUser");
        return user == null ? 0 : notificationService.getUnreadCount(user.getId());
    }
}
