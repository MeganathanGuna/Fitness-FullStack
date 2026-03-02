package com.example.fitness.controller;

import com.example.fitness.dto.NutritionLogRequest;
import com.example.fitness.dto.NutritionLogResponse;
import com.example.fitness.service.NutritionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/nutrition")
@RequiredArgsConstructor
public class NutritionController {

    private final NutritionService nutritionService;

    @PostMapping("/log")
    public ResponseEntity<NutritionLogResponse> logNutrition(@RequestBody NutritionLogRequest request) {
        return ResponseEntity.ok(nutritionService.createNutritionLog(request));
    }

    @GetMapping("/logs")
    public ResponseEntity<List<NutritionLogResponse>> getMyNutritionLogs() {
        return ResponseEntity.ok(nutritionService.getMyNutritionLogs());
    }
}