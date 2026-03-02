package com.example.fitness.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "nutrition_logs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NutritionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String mealType;          // e.g. "Breakfast", "Lunch", "Snack"

    private Integer calories;

    private Integer proteinGrams;

    private Integer fatGrams;

    private Integer carbsGrams;

    private LocalDate logDate;

    @Column(length = 500)
    private String notes;             // e.g. "Ate salad with chicken"
}