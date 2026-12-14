package com.classroom.service;

import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.classroom.entity.User;
import com.classroom.repository.UserRepository;

import lombok.RequiredArgsConstructor;

/**
 * Upgrades plain-text passwords from older versions of the app to BCrypt.
 * New registrations are hashed immediately; this only handles old rows.
 */
@Component
@RequiredArgsConstructor
public class PasswordMigration {

    private final UserRepository userRepository;
    private final PasswordService passwordService;

    @EventListener(ContextRefreshedEvent.class)
    public void migratePlainTextPasswords(ContextRefreshedEvent event) {
        // Run once for the root application context, not again for the MVC context.
        if (event.getApplicationContext().getParent() != null) {
            return;
        }
        for (User user : userRepository.findAll()) {
            if (user.getPassword() != null && !passwordService.isHashed(user.getPassword())) {
                user.setPassword(passwordService.hash(user.getPassword()));
                userRepository.save(user);
            }
        }
    }
}
