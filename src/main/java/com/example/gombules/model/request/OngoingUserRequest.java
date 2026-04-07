package com.example.gombules.model.request;

import com.example.gombules.model.enums.GoalCode;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class OngoingUserRequest {

    @NotNull
    private GoalCode goal;

    @NotNull
    private  Integer heightCm;
    @NotNull
    private  Integer weightKg;

    @NotBlank
    @Size(max = 120)
    @JsonProperty("motivationLevel")
    private String motivationLevel;

    @NotBlank
    @Size(max = 120)
    @JsonProperty("activityLevel")
    private String activityLevel;

    @NotBlank
    @JsonProperty("healthNotes")
    private String healthNotes;

    @NotEmpty
    @JsonProperty("dislikedFoods")
    private List<String> dislikedFoods = new ArrayList<>();

    public void setDislikedFoods(List<String> dislikedFoods) {
        this.dislikedFoods = dislikedFoods != null ? dislikedFoods : new ArrayList<>();
    }

}
