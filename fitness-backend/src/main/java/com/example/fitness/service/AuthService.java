package com.example.fitness.service;

import com.example.fitness.dto.LoginRequest;
import com.example.fitness.dto.RegisterRequest;
import com.example.fitness.entity.User;
import com.example.fitness.entity.UserProfile;
import com.example.fitness.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    public String register(RegisterRequest req) {
        if (userRepository.findByEmail(req.email()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = User.builder()
                .email(req.email())
                .password(req.password())          // plain text for now
                .build();

        // Create profile first
        UserProfile profile = UserProfile.builder()
                .user(user)
                .age(req.age())
                .gender(req.gender())
                .heightCm(req.heightCm())
                .weightKg(req.weightKg())
                .fitnessGoal(req.fitnessGoal())
                .preferences(req.preferences())
                .build();

        // Link profile to user
        user.setProfile(profile);

        // Save user (should cascade save profile if @OneToOne(cascade = CascadeType.ALL) is set)
        user = userRepository.save(user);

        // If cascade is not working, save profile explicitly
        // userProfileRepository.save(profile);  // uncomment if needed

        return "Registration successful. You can now log in.";
    }

    public String login(LoginRequest req) {
        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (!req.password().equals(user.getPassword())) {
            throw new BadCredentialsException("Invalid password");
        }

        // Manually create and set authentication in security context
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                user.getEmail(),               // principal = email
                null,                          // no credentials needed after login
                user.getAuthorities()          // authorities from UserDetails
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        return "Login successful";
    }
}