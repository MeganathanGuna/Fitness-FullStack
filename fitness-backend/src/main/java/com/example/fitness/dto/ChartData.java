package com.example.fitness.dto;

import java.time.LocalDate;

public record ChartData(
        LocalDate date,
        Double value  // weight, calories, etc.
) {}