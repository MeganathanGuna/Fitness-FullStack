package com.example.fitness.service;

import com.example.fitness.dto.NutritionLogRequest;
import com.example.fitness.dto.NutritionLogResponse;
import com.example.fitness.entity.NutritionLog;
import com.example.fitness.entity.User;
import com.example.fitness.repository.NutritionLogRepository;
import com.example.fitness.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NutritionService {

    private final NutritionLogRepository nutritionLogRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        // Temporary: return first user
        return userRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new RuntimeException("No users in database"));
    }

    public NutritionLogResponse createNutritionLog(NutritionLogRequest request) {
        User user = getCurrentUser();

        NutritionLog log = NutritionLog.builder()
                .user(user)
                .mealType(request.mealType())
                .calories(request.calories())
                .proteinGrams(request.proteinGrams())
                .fatGrams(request.fatGrams())
                .carbsGrams(request.carbsGrams())
                .logDate(request.logDate() != null ? request.logDate() : LocalDate.now())
                .notes(request.notes())
                .build();

        log = nutritionLogRepository.save(log);

        return mapToResponse(log);
    }

    public List<NutritionLogResponse> getMyNutritionLogs() {
        User user = getCurrentUser();
        return nutritionLogRepository.findByUserId(user.getId()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private NutritionLogResponse mapToResponse(NutritionLog log) {
        return new NutritionLogResponse(
                log.getId(),
                log.getMealType(),
                log.getCalories(),
                log.getProteinGrams(),
                log.getFatGrams(),
                log.getCarbsGrams(),
                log.getLogDate(),
                log.getNotes()
        );
    }
}