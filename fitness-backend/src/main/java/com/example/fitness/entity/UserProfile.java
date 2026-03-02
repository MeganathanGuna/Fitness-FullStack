package com.example.fitness.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private Integer age;
    private String gender;      // MALE, FEMALE, OTHER
    private Double heightCm;
    private Double weightKg;
    private String fitnessGoal; // WEIGHT_LOSS, MUSCLE_GAIN, MAINTENANCE, ENDURANCE
    @Column(columnDefinition = "TEXT")
    private String preferences; // e.g. "vegetarian,no-dairy,home-workout"
}
