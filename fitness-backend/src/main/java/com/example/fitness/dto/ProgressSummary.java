package com.example.fitness.dto;

public record ProgressSummary(
        Double avgCaloriesBurned,
        Double avgCaloriesConsumed,
        Double weightChange,
        Double currentBmi,
        Double avgDeficitSurplus
) {}