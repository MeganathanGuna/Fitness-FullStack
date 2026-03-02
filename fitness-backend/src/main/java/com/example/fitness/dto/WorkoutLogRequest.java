package com.example.fitness.dto;

import java.time.LocalDate;

public record WorkoutLogRequest(
        String activityType,
        Integer durationMinutes,
        Integer caloriesBurned,
        LocalDate logDate,
        String notes
) {}