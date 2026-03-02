package com.example.fitness.dto;

import java.time.LocalDate;

public record NutritionLogRequest(
        String mealType,
        Integer calories,
        Integer proteinGrams,
        Integer fatGrams,
        Integer carbsGrams,
        LocalDate logDate,
        String notes
) {}