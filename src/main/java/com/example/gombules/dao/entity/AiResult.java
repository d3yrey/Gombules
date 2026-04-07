//package com.example.gombules.dao.entity;
//
//import jakarta.persistence.*;
//import lombok.Getter;
//import lombok.Setter;
//
//import java.time.Instant;
//
//public class AiResult {
//    @Entity
//    @Table(name = "ai_results")
//    @Getter
//    @Setter
//    public class AIResult {
//
//        @Id
//        @GeneratedValue(strategy = GenerationType.IDENTITY)
//        private Long id;
//
//        @Column(name = "survey_id", nullable = false)
//        private Long surveyId;
//
//        @Column(name = "ai_response", nullable = false, columnDefinition = "TEXT")
//        private String aiResponse;
//
//        @Column(name = "created_at")
//        private Instant createdAt;
//
//        @PrePersist
//        void prePersist() {
//            if (createdAt == null) {
//                createdAt = Instant.now();
//            }
//        }
//    }
//}
