package com.example.fitness.controller;

import com.example.fitness.dto.WorkoutLogRequest;
import com.example.fitness.dto.WorkoutLogResponse;
import com.example.fitness.service.WorkoutService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workout")
@RequiredArgsConstructor
public class WorkoutController {

    private final WorkoutService workoutService;

    @PostMapping("/log")
    public ResponseEntity<WorkoutLogResponse> createLog(@RequestBody WorkoutLogRequest request) {
        return ResponseEntity.ok(workoutService.createLog(request));
    }

    @GetMapping("/logs")
    public ResponseEntity<List<WorkoutLogResponse>> getMyLogs() {
        return ResponseEntity.ok(workoutService.getMyLogs());
    }
}