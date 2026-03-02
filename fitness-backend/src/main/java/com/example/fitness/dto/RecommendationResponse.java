package com.example.fitness.dto;

import java.time.LocalDateTime;

public record RecommendationResponse(
        Long id,
        String content,
        LocalDateTime generatedAt
) {}