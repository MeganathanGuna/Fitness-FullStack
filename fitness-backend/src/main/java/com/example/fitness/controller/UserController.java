package com.example.fitness.controller;

import com.example.fitness.dto.ProfileResponse;
import com.example.fitness.dto.RecommendationResponse;
import com.example.fitness.dto.RegisterRequest;
import com.example.fitness.service.RecommendationService;
import com.example.fitness.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final RecommendationService recommendationService;

    @GetMapping("/profile")
    public ResponseEntity<ProfileResponse> getProfile() {
        return ResponseEntity.ok(userService.getCurrentUserProfile());
    }

    @GetMapping("/recommendation")
    public ResponseEntity<RecommendationResponse> getRecommendation(
            @RequestParam(required = false) String foodQuery) {
        RecommendationResponse rec = recommendationService.generateRecommendation(foodQuery);
        if (rec.content().isBlank()) {
            return ResponseEntity.ok(new RecommendationResponse(null, "No recommendation generated yet. Add some logs first.", LocalDateTime.now()));
        }
        return ResponseEntity.ok(rec);
    }

    @GetMapping("/recommendations")
    public ResponseEntity<List<RecommendationResponse>> getMyRecommendations() {
        return ResponseEntity.ok(recommendationService.getMyRecommendations());
    }

    @PutMapping("/profile")
    public ResponseEntity<ProfileResponse> updateProfile(@RequestBody RegisterRequest update) {
        return ResponseEntity.ok(userService.updateProfile(update));
    }
}
