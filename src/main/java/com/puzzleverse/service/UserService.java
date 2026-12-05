package com.puzzleverse.service;

import com.puzzleverse.dto.ProfileUpdateRequest;
import com.puzzleverse.dto.RegisterRequest;
import com.puzzleverse.entity.Role;
import com.puzzleverse.entity.Score;
import com.puzzleverse.entity.User;
import com.puzzleverse.exception.DuplicateResourceException;
import com.puzzleverse.exception.ResourceNotFoundException;
import com.puzzleverse.repository.ScoreRepository;
import com.puzzleverse.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Manages user registration, profile updates, and admin user administration.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final ScoreRepository scoreRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       ScoreRepository scoreRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.scoreRepository = scoreRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User registerPlayer(RegisterRequest request) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase();

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match.");
        }
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Username '" + username + "' is already taken.");
        }
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("An account with email '" + email + "' already exists.");
        }

        User user = new User(
                username,
                email,
                passwordEncoder.encode(request.getPassword()),
                request.getFullName().trim(),
                Role.USER
        );
        user.setAvatarColor(pickAvatarColor(username));
        User saved = userRepository.save(user);

        scoreRepository.save(new Score(saved));
        return saved;
    }

    public User getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }

    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }

    public List<User> getAllUsers() {
        return userRepository.findAllByOrderByCreatedAtDesc();
    }

    public long countPlayers() {
        return userRepository.countByRole(Role.USER);
    }

    @Transactional
    public User updateProfile(String username, ProfileUpdateRequest request) {
        User user = getByUsername(username);
        String newEmail = request.getEmail().trim().toLowerCase();

        if (!user.getEmail().equalsIgnoreCase(newEmail) && userRepository.existsByEmail(newEmail)) {
            throw new DuplicateResourceException("Email '" + newEmail + "' is already used by another account.");
        }

        user.setFullName(request.getFullName().trim());
        user.setEmail(newEmail);
        user.setBio(request.getBio() != null ? request.getBio().trim() : "");
        if (request.getAvatarColor() != null && request.getAvatarColor().matches("^#[0-9a-fA-F]{6}$")) {
            user.setAvatarColor(request.getAvatarColor());
        }

        if (request.getNewPassword() != null && !request.getNewPassword().isBlank()) {
            if (request.getNewPassword().length() < 6) {
                throw new IllegalArgumentException("New password must be at least 6 characters long.");
            }
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        }

        return userRepository.save(user);
    }

    @Transactional
    public void toggleUserStatus(Long userId, String adminUsername) {
        User target = getById(userId);
        if (target.getUsername().equals(adminUsername)) {
            throw new IllegalArgumentException("You cannot disable your own administrator account.");
        }
        target.setEnabled(!target.isEnabled());
        userRepository.save(target);
    }

    @Transactional
    public void deleteUser(Long userId, String adminUsername) {
        User target = getById(userId);
        if (target.getUsername().equals(adminUsername)) {
            throw new IllegalArgumentException("You cannot delete your own administrator account.");
        }
        userRepository.delete(target);
    }

    private String pickAvatarColor(String seed) {
        String[] palette = {"#6366f1", "#4f46e5", "#7c3aed", "#2563eb", "#0284c7", "#8b5cf6"};
        int idx = Math.abs(seed.hashCode()) % palette.length;
        return palette[idx];
    }
}
