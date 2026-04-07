package com.example.gombules.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RegistrationResponse {
    private Long   userId;
    private String fullName;
    private String email;
    private String message;
}

