package com.example.gombules.model.request;

import com.example.gombules.model.enums.CountryCode;
import com.example.gombules.model.enums.GenderCode;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegistrationRequest {
    @NotBlank
    @Size(max = 120)
    private String FullName;

    @NotBlank
    @Size(max = 32)
    private String phone;

    @NotBlank
    @Email
    private String email;

    @NotNull
    @Min(1)
    @Max(120)
    private Integer age;

    @NotNull
    private CountryCode country;

    @NotNull
    private GenderCode gender;
}
