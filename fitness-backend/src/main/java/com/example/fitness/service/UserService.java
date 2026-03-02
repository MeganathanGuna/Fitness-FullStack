package com.example.fitness.service;

import com.example.fitness.dto.ProfileResponse;
import com.example.fitness.dto.RegisterRequest;
import com.example.fitness.entity.User;
import com.example.fitness.entity.UserProfile;
import com.example.fitness.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public ProfileResponse getCurrentUserProfile() {
        // Temporary: return first user in DB (for dev/testing)
        User user = userRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new RuntimeException("No users in database"));

        UserProfile p = user.getProfile();
        if (p == null) {
            throw new RuntimeException("Profile not created");
        }

        return new ProfileResponse(
                user.getId(),
                user.getEmail(),
                p.getAge(),
                p.getGender(),
                p.getHeightCm(),
                p.getWeightKg(),
                p.getFitnessGoal(),
                p.getPreferences()
        );
    }

    public ProfileResponse updateProfile(RegisterRequest update) {
        // Temporary: update first user
        User user = userRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new RuntimeException("No users in database"));

        UserProfile profile = user.getProfile();
        if (profile == null) {
            profile = UserProfile.builder().user(user).build();
            user.setProfile(profile);
        }

        profile.setAge(update.age());
        profile.setGender(update.gender());
        profile.setHeightCm(update.heightCm());
        profile.setWeightKg(update.weightKg());
        profile.setFitnessGoal(update.fitnessGoal());
        profile.setPreferences(update.preferences());

        userRepository.save(user); // save changes

        return new ProfileResponse(
                user.getId(),
                user.getEmail(),
                profile.getAge(),
                profile.getGender(),
                profile.getHeightCm(),
                profile.getWeightKg(),
                profile.getFitnessGoal(),
                profile.getPreferences()
        );
    }
}