package com.example.fitness.dto;

public record ProfileResponse(
        Long userId,
        String email,
        Integer age,
        String gender,
        Double heightCm,
        Double weightKg,
        String fitnessGoal,
        String preferences
) {}
