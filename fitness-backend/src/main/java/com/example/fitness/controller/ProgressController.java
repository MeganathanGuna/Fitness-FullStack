package com.example.fitness.controller;

import com.example.fitness.dto.ChartData;
import com.example.fitness.dto.ProgressSummary;
import com.example.fitness.dto.WeightLogRequest;
import com.example.fitness.dto.WeightLogResponse;
import com.example.fitness.service.ProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/progress")
@RequiredArgsConstructor
public class ProgressController {

    private final ProgressService progressService;

    @PostMapping("/weight-log")
    public ResponseEntity<WeightLogResponse> logWeight(@RequestBody WeightLogRequest request) {
        return ResponseEntity.ok(progressService.logWeight(request));
    }

    @GetMapping("/summary")
    public ResponseEntity<ProgressSummary> getSummary(@RequestParam(defaultValue = "week") String period) {
        return ResponseEntity.ok(progressService.getSummary(period));
    }

    @GetMapping("/charts")
    public ResponseEntity<List<ChartData>> getChartData(@RequestParam String type) {
        return ResponseEntity.ok(progressService.getChartData(type));
    }
}