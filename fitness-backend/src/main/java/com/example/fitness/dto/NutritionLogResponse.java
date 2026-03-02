package com.example.fitness.dto;

import java.time.LocalDate;

public record NutritionLogResponse(
        Long id,
        String mealType,
        Integer calories,
        Integer proteinGrams,
        Integer fatGrams,
        Integer carbsGrams,
        LocalDate logDate,
        String notes
) {}