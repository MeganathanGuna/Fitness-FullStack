package com.example.fitness.repository;

import com.example.fitness.entity.NutritionLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NutritionLogRepository extends JpaRepository<NutritionLog, Long> {
    List<NutritionLog> findByUserId(Long userId);
}