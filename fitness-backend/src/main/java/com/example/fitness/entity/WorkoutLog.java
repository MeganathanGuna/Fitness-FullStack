package com.example.fitness.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "workout_logs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkoutLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String activityType;      // e.g. "Running", "Weight Lifting", "Yoga"

    private Integer durationMinutes;

    private Integer caloriesBurned;

    private LocalDate logDate;

    @Column(length = 500)
    private String notes;
}