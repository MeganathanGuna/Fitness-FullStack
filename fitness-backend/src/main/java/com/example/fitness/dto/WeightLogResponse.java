package com.example.fitness.dto;

import java.time.LocalDate;

public record WeightLogResponse(
        Long id,
        Double weightKg,
        LocalDate logDate
) {}