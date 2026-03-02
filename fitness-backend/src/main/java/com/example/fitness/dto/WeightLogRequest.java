package com.example.fitness.dto;

import java.time.LocalDate;

public record WeightLogRequest(
        Double weightKg,
        LocalDate logDate
) {}