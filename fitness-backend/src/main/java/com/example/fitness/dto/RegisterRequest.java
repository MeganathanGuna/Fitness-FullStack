package com.example.fitness.dto;

public record RegisterRequest(
        String email,
        String password,
        Integer age,
        String gender,
        Double heightCm,
        Double weightKg,
        String fitnessGoal,
        String preferences
) {}
