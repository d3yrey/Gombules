package com.example.gombules.dao.entity;

import com.example.gombules.model.enums.CountryCode;
import com.example.gombules.model.enums.GenderCode;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "phone", nullable = false)
    private String phone;

    @Column(name = "age", nullable = false)
    private Integer age;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false)
    private GenderCode gender;

    @Enumerated(EnumType.STRING)
    @Column(name = "country", nullable = false)
    private CountryCode country;

    // OngoingUserRequest-dən doldurulur
    @Column(name = "weight")
    private Integer weight;

    @Column(name = "height")
    private Integer height;

    @Column(name = "goal")
    private String goal;

    @Column(name = "motivation_level")
    private String motivationLevel;

    @Column(name = "activity_level")
    private String activityLevel;

    @Column(name = "health_notes")
    private String healthNotes;

    @Column(name = "disliked_foods", columnDefinition = "TEXT")
    private String dislikedFoods;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}