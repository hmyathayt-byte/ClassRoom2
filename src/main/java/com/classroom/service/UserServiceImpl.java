package com.classroom.service;

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.entity.User;
import com.classroom.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+)*"
            + "@(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+[A-Za-z]{2,63}$");

    private final UserRepository userRepository;
    private final PasswordService passwordService;
    private final NotificationService notificationService;
    private final JoinRequestService joinRequestService;

    @Override
    public User register(User user) {
        if (user == null) {
            throw new IllegalArgumentException("Please fill in the registration form.");
        }

        String name = trim(user.getName());
        String email = normalizeEmail(user.getEmail());
        String password = user.getPassword();

        if (isBlank(name) || isBlank(email) || isBlank(password)) {
            throw new IllegalArgumentException("Name, email and password are required.");
        }
        if (!isValidEmail(email)) {
            throw new IllegalArgumentException("Enter a valid email address, such as name@example.com.");
        }
        if (!isSixDigitPassword(password)) {
            throw new IllegalArgumentException("Password must be exactly 6 digits.");
        }
        if (userRepository.findByEmail(email) != null) {
            throw new IllegalArgumentException("This email is already registered.");
        }

        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordService.hash(password));
        return userRepository.save(user);
    }

    @Override
    public User login(String email, String password) {
        User user = userRepository.findByEmail(normalizeEmail(email));
        if (user == null || !passwordService.matches(password, user.getPassword())) {
            return null;
        }

        // Upgrade an old plain-text password to BCrypt after a successful login.
        if (!passwordService.isHashed(user.getPassword())) {
            user.setPassword(passwordService.hash(password));
            user = userRepository.save(user);
        }
        return user;
    }

    @Override
    public User getUser(Integer id) {
        return userRepository.findById(id);
    }

    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(normalizeEmail(email));
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public boolean isValidEmail(String email) {
        if (isBlank(email) || email.length() > 254) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }

    @Override
    public User updateProfile(Integer userId, String name) {
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("Account not found.");
        }

        String cleanName = trim(name);
        if (isBlank(cleanName)) {
            throw new IllegalArgumentException("Name is required.");
        }

        // Email is used to log in, so the settings page does not change it.
        user.setName(cleanName);
        return userRepository.save(user);
    }

    @Override
    public User updateRecoveryEmail(Integer userId, String currentPassword, String recoveryEmail) {
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("Account not found.");
        }
        if (!passwordService.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("Current password is wrong.");
        }

        String cleanRecoveryEmail = normalizeEmail(recoveryEmail);
        if (!isBlank(cleanRecoveryEmail)) {
            if (!isValidEmail(cleanRecoveryEmail)) {
                throw new IllegalArgumentException(
                        "Enter a valid recovery email address, such as another-address@gmail.com.");
            }
        } else {
            cleanRecoveryEmail = null;
        }

        user.setRecoveryEmail(cleanRecoveryEmail);
        return userRepository.save(user);
    }

    @Override
    public void changePassword(Integer userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("Account not found.");
        }
        if (!passwordService.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("Current password is wrong.");
        }
        if (!isSixDigitPassword(newPassword)) {
            throw new IllegalArgumentException("New password must be exactly 6 digits.");
        }

        user.setPassword(passwordService.hash(newPassword));
        userRepository.save(user);
    }

    @Override
    public void resetPassword(Integer userId, String newPassword) {
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("Account not found.");
        }
        if (!isSixDigitPassword(newPassword)) {
            throw new IllegalArgumentException("New password must be exactly 6 digits.");
        }

        user.setPassword(passwordService.hash(newPassword));
        userRepository.save(user);
    }

    @Override
    public void deleteUser(Integer id) {
        joinRequestService.deleteForUser(id);
        notificationService.deleteForUser(id);
        userRepository.deleteById(id);
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private String normalizeEmail(String value) {
        return value == null ? null : value.trim().toLowerCase();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public boolean isSixDigitPassword(String value) {
        return value != null && value.matches("\\d{6}");
    }
}
