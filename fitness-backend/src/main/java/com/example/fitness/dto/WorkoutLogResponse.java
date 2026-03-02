package com.example.fitness.dto;

import java.time.LocalDate;

public record WorkoutLogResponse(
        Long id,
        String activityType,
        Integer durationMinutes,
        Integer caloriesBurned,
        LocalDate logDate,
        String notes
) {}