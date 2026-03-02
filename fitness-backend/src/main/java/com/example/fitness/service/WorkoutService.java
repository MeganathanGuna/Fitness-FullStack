package com.example.fitness.service;

import com.example.fitness.dto.WorkoutLogRequest;
import com.example.fitness.dto.WorkoutLogResponse;
import com.example.fitness.entity.User;
import com.example.fitness.entity.WorkoutLog;
import com.example.fitness.repository.UserRepository;
import com.example.fitness.repository.WorkoutLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkoutService {

    private final WorkoutLogRepository workoutLogRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        // Temporary: return first user
        return userRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new RuntimeException("No users in database"));
    }

    public WorkoutLogResponse createLog(WorkoutLogRequest request) {
        User user = getCurrentUser();

        WorkoutLog log = WorkoutLog.builder()
                .user(user)
                .activityType(request.activityType())
                .durationMinutes(request.durationMinutes())
                .caloriesBurned(request.caloriesBurned())
                .logDate(request.logDate())
                .notes(request.notes())
                .build();

        log = workoutLogRepository.save(log);

        return new WorkoutLogResponse(
                log.getId(),
                log.getActivityType(),
                log.getDurationMinutes(),
                log.getCaloriesBurned(),
                log.getLogDate(),
                log.getNotes()
        );
    }

    public List<WorkoutLogResponse> getMyLogs() {
        User user = getCurrentUser();
        return workoutLogRepository.findByUserId(user.getId()).stream()
                .map(log -> new WorkoutLogResponse(
                        log.getId(),
                        log.getActivityType(),
                        log.getDurationMinutes(),
                        log.getCaloriesBurned(),
                        log.getLogDate(),
                        log.getNotes()
                ))
                .collect(Collectors.toList());
    }
}