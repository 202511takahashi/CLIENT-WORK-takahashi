package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.form.SignupForm;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;

@Service
public class UserService {

    private static final String DEFAULT_THEME = "soft";
    private static final String FOCUS_THEME = "focus";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(normalizeEmail(email));
    }

    public User register(SignupForm form) {
        User user = new User(
                form.getName().trim(),
                normalizeEmail(form.getEmail()),
                passwordEncoder.encode(form.getPassword()),
                LocalDateTime.now(),
                normalizeTheme(form.getTheme()));
        return userRepository.save(user);
    }

    public Optional<User> authenticate(String email, String password) {
        Optional<User> user = userRepository.findByEmail(normalizeEmail(email));
        if (user.isEmpty()) {
            return Optional.empty();
        }
        if (!passwordEncoder.matches(password, user.get().getPassword())) {
            return Optional.empty();
        }
        return user;
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(normalizeEmail(email));
    }

    public Optional<User> findById(Long userId) {
        if (userId == null) {
            return Optional.empty();
        }
        return userRepository.findById(userId);
    }

    public User updateTheme(Long userId, String theme) {
        User user = findById(userId).orElseThrow();
        user.setTheme(normalizeTheme(theme));
        return userRepository.save(user);
    }

    public String resolveTheme(User user) {
        return user == null ? DEFAULT_THEME : normalizeTheme(user.getTheme());
    }

    public String normalizeTheme(String theme) {
        String normalizedTheme = theme == null ? "" : theme.trim().toLowerCase(Locale.ROOT);
        return FOCUS_THEME.equals(normalizedTheme) || "calm".equals(normalizedTheme) ? FOCUS_THEME : DEFAULT_THEME;
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
