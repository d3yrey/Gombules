package com.example.gombules.controller;

import com.example.gombules.model.request.OngoingUserRequest;
import com.example.gombules.model.request.RegistrationRequest;
import com.example.gombules.model.response.DietPlanResponse;
import com.example.gombules.model.response.RegistrationResponse;
import com.example.gombules.service.UserSubmissonService;
import com.example.gombules.service.UserValidationException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {
    private final UserSubmissonService userSubmissonService;
    // Qeydiyyat üçün endpoint
    @PostMapping("register")
    public ResponseEntity<?> register(@Valid @RequestBody RegistrationRequest request) throws UserValidationException {
        RegistrationResponse response = userSubmissonService.submit(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    // OngoingUserRequest validasiyası və diyet planı yaradılması üçün endpoint
    @PostMapping("/{userId}/diet-plan")
    public ResponseEntity<DietPlanResponse> generateDietPlan(
            @PathVariable Long userId,
            @Valid @RequestBody OngoingUserRequest request
    ) throws UserValidationException {
        DietPlanResponse response = userSubmissonService.generateDietPlan(userId, request);
        return ResponseEntity.ok(response);
    }

}
