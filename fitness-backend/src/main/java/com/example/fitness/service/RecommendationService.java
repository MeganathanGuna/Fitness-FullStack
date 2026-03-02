package com.example.fitness.service;

import com.example.fitness.dto.RecommendationResponse;
import com.example.fitness.entity.NutritionLog;
import com.example.fitness.entity.Recommendation;
import com.example.fitness.entity.User;
import com.example.fitness.entity.UserProfile;
import com.example.fitness.entity.WorkoutLog;
import com.example.fitness.repository.NutritionLogRepository;
import com.example.fitness.repository.RecommendationRepository;
import com.example.fitness.repository.UserRepository;
import com.example.fitness.repository.WorkoutLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final UserRepository userRepository;
    private final WorkoutLogRepository workoutLogRepository;
    private final NutritionLogRepository nutritionLogRepository;
    private final RecommendationRepository recommendationRepository;

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${groq.api-key:}")
    private String groqApiKey;

    private User getCurrentUser() {
        return userRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new RuntimeException("No users in database"));
    }

    public RecommendationResponse generateRecommendation(String foodQuery) {
        User user = getCurrentUser();
        UserProfile profile = user.getProfile();

        if (profile == null) {
            return new RecommendationResponse(null,
                    "Please complete your profile first (age, height, weight, goal) to get personalized recommendations.",
                    LocalDateTime.now());
        }

        // Gather data
        double weightKg = profile.getWeightKg() != null ? profile.getWeightKg() : 0.0;
        double heightCm = profile.getHeightCm() != null ? profile.getHeightCm() : 170.0;
        String goal = profile.getFitnessGoal() != null ? profile.getFitnessGoal() : "MAINTENANCE";
        String preferences = profile.getPreferences() != null ? profile.getPreferences() : "";

        double bmi = heightCm > 0 ? weightKg / Math.pow(heightCm / 100.0, 2) : 0.0;

        LocalDate sevenDaysAgo = LocalDate.now().minusDays(7);
        List<WorkoutLog> workouts = workoutLogRepository.findByUserId(user.getId()).stream()
                .filter(log -> log.getLogDate() != null && !log.getLogDate().isBefore(sevenDaysAgo))
                .toList();

        List<NutritionLog> nutrition = nutritionLogRepository.findByUserId(user.getId()).stream()
                .filter(log -> log.getLogDate() != null && !log.getLogDate().isBefore(sevenDaysAgo))
                .toList();

        int totalBurned = workouts.stream().mapToInt(l -> l.getCaloriesBurned() != null ? l.getCaloriesBurned() : 0).sum();
        int totalConsumed = nutrition.stream().mapToInt(l -> l.getCalories() != null ? l.getCalories() : 0).sum();
        int avgDeficit = (totalConsumed - totalBurned) / Math.max(1, 7);

        // IMPROVED PROMPT — asks for goal-specific suggestions
        String prompt = String.format("""
            You are an expert fitness and nutrition coach. Create a warm, motivating, highly personalized daily recommendation for this user based on their goal.

            User Profile:
            - Age: %d (if known)
            - Goal: %s
            - Current BMI: %.1f
            - Preferences: %s
            - Last 7 days stats:
              • Total calories burned: %d kcal
              • Total calories consumed: %d kcal
              • Average daily deficit/surplus: %d kcal

            If the goal is WEIGHT_LOSS, focus on:
            - Calorie deficit strategies
            - Cardio + strength workouts
            - High-protein, high-fiber food ideas
            - Portion control tips

            Structure the response exactly like this (use emojis):
            1. Friendly greeting + Quick Stats summary
            2. Personalized goal advice (explain why current stats are good/bad for WEIGHT_LOSS)
            3. 4–5 actionable daily tips (mix of workouts, nutrition, habits)
            4. One specific food or meal suggestion (with approx calories/protein)
            5. Motivational closing sentence

            Tone: encouraging, friendly, realistic. No markdown formatting. Max 400 words.
            """,
                profile.getAge() != null ? profile.getAge() : 25,  // fallback age
                goal,
                bmi,
                preferences,
                totalBurned,
                totalConsumed,
                avgDeficit);

        String aiContent = callGroq(prompt);

        String finalContent = aiContent.isBlank()
                ? "Hi! Here's your basic fitness update:\n" +
                "Calories burned: " + totalBurned + " kcal\n" +
                "Calories eaten: " + totalConsumed + " kcal\n" +
                "Keep logging to get better advice!"
                : aiContent;

        // Save
        Recommendation rec = Recommendation.builder()
                .user(user)
                .content(finalContent)
                .generatedAt(LocalDateTime.now())
                .build();

        rec = recommendationRepository.save(rec);

        return new RecommendationResponse(rec.getId(), rec.getContent(), rec.getGeneratedAt());
    }

    // ── Groq call (already working for you)
    private String callGroq(String prompt) {
        if (groqApiKey.isBlank()) {
            return "";
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + groqApiKey);
            headers.set("Content-Type", "application/json");

            String escapedPrompt = prompt.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n");

            String requestBody = String.format("""
                {
                  "model": "llama-3.3-70b-versatile",
                  "messages": [{"role": "user", "content": "%s"}],
                  "max_tokens": 600,
                  "temperature": 0.7
                }
                """, escapedPrompt);

            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    "https://api.groq.com/openai/v1/chat/completions",
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            Map body = response.getBody();
            if (body != null && body.containsKey("choices")) {
                List<Map> choices = (List<Map>) body.get("choices");
                if (!choices.isEmpty()) {
                    Map message = (Map) choices.get(0).get("message");
                    return (String) message.get("content");
                }
            }
            return "";
        } catch (Exception e) {
            System.err.println("Groq error: " + e.getMessage());
            return "Error with Groq: " + e.getMessage();
        }
    }

    public List<RecommendationResponse> getMyRecommendations() {
        User user = getCurrentUser();
        return recommendationRepository.findByUserId(user.getId()).stream()
                .map(rec -> new RecommendationResponse(
                        rec.getId(),
                        rec.getContent(),
                        rec.getGeneratedAt()
                ))
                .collect(Collectors.toList());
    }
}