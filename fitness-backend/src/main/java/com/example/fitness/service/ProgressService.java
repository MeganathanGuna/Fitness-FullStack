package com.example.fitness.service;

import com.example.fitness.dto.ChartData;
import com.example.fitness.dto.ProgressSummary;
import com.example.fitness.dto.WeightLogRequest;
import com.example.fitness.dto.WeightLogResponse;
import com.example.fitness.entity.NutritionLog;
import com.example.fitness.entity.User;
import com.example.fitness.entity.UserProfile;
import com.example.fitness.entity.WeightLog;
import com.example.fitness.entity.WorkoutLog;
import com.example.fitness.repository.NutritionLogRepository;
import com.example.fitness.repository.UserRepository;
import com.example.fitness.repository.WeightLogRepository;
import com.example.fitness.repository.WorkoutLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProgressService {

    private final UserRepository userRepository;
    private final WeightLogRepository weightLogRepository;
    private final WorkoutLogRepository workoutLogRepository;
    private final NutritionLogRepository nutritionLogRepository;

    private User getCurrentUser() {
        // Temporary: return first user
        return userRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new RuntimeException("No users in database"));
    }

    public WeightLogResponse logWeight(WeightLogRequest request) {
        User user = getCurrentUser();

        WeightLog log = WeightLog.builder()
                .user(user)
                .weightKg(request.weightKg())
                .logDate(request.logDate() != null ? request.logDate() : LocalDate.now())
                .build();

        log = weightLogRepository.save(log);

        // Update profile weight
        UserProfile profile = user.getProfile();
        if (profile != null) {
            profile.setWeightKg(log.getWeightKg());
            userRepository.save(user);
        }

        return new WeightLogResponse(log.getId(), log.getWeightKg(), log.getLogDate());
    }

    public ProgressSummary getSummary(String period) {
        User user = getCurrentUser();
        LocalDate startDate = "week".equalsIgnoreCase(period) ? LocalDate.now().minusDays(7) : LocalDate.now().minusMonths(1);

        List<WorkoutLog> workouts = workoutLogRepository.findByUserId(user.getId()).stream()
                .filter(log -> !log.getLogDate().isBefore(startDate))
                .toList();

        List<NutritionLog> nutrition = nutritionLogRepository.findByUserId(user.getId()).stream()
                .filter(log -> !log.getLogDate().isBefore(startDate))
                .toList();

        double totalBurned = workouts.stream().mapToDouble(WorkoutLog::getCaloriesBurned).sum();
        double totalConsumed = nutrition.stream().mapToDouble(NutritionLog::getCalories).sum();
        int days = (int) (LocalDate.now().toEpochDay() - startDate.toEpochDay()) + 1;
        double avgBurned = totalBurned / days;
        double avgConsumed = totalConsumed / days;
        double avgDeficitSurplus = avgConsumed - avgBurned;

        List<WeightLog> weights = weightLogRepository.findByUserIdOrderByLogDateAsc(user.getId());
        double weightChange = 0;
        if (weights.size() >= 2) {
            weightChange = weights.get(weights.size() - 1).getWeightKg() - weights.get(0).getWeightKg();
        }

        UserProfile profile = user.getProfile();
        double bmi = 0;
        if (profile != null && profile.getHeightCm() != null && profile.getWeightKg() != null) {
            double heightM = profile.getHeightCm() / 100.0;
            bmi = profile.getWeightKg() / (heightM * heightM);
        }

        return new ProgressSummary(avgBurned, avgConsumed, weightChange, bmi, avgDeficitSurplus);
    }

    public List<ChartData> getChartData(String type) {
        User user = getCurrentUser();
        List<ChartData> data = new ArrayList<>();

        if ("weight".equalsIgnoreCase(type)) {
            List<WeightLog> weights = weightLogRepository.findByUserIdOrderByLogDateAsc(user.getId());
            for (WeightLog log : weights) {
                data.add(new ChartData(log.getLogDate(), log.getWeightKg()));
            }
        } else if ("calories_burned".equalsIgnoreCase(type)) {
            List<WorkoutLog> workouts = workoutLogRepository.findByUserId(user.getId());
            for (WorkoutLog log : workouts) {
                data.add(new ChartData(log.getLogDate(), (double) log.getCaloriesBurned()));
            }
        } else if ("calories_consumed".equalsIgnoreCase(type)) {
            List<NutritionLog> nutrition = nutritionLogRepository.findByUserId(user.getId());
            for (NutritionLog log : nutrition) {
                data.add(new ChartData(log.getLogDate(), (double) log.getCalories()));
            }
        }

        return data;
    }
}