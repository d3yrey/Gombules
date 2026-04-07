package com.example.gombules.model.enums;

public enum GoalCode {
    LOSE_WEIGHT("lose_weight"),
    GAIN_WEIGHT("gain_weight"),
    MAINTAIN("maintain"),
    MUSCLE_GAIN("muscle_gain"),
    HEALTHY_EATING("healthy_eating");

    private final String code;


    GoalCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

}
