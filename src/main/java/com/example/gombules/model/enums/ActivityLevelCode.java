package com.example.gombules.model.enums;

import lombok.Getter;

@Getter
public enum ActivityLevelCode {

    SEDENTARY("sedentary", 1.2),
    LIGHT("light", 1.375),
    MODERATE("moderate", 1.55),
    ACTIVE("active", 1.725),
    VERY_ACTIVE("very_active", 1.9);

    //string identfe edir birde  db ve apida saxlamaq ucun
    private final String code;
    //aktivlik səviyyəsinə uyğun enerji xərc
    private final double tdeeMultiplier;

    ActivityLevelCode(String code, double tdeeMultiplier) {
        this.code = code;
        this.tdeeMultiplier = tdeeMultiplier;
    }



    public static double tdeeMultiplier(String code) {
        if (code == null) {
            return MODERATE.tdeeMultiplier;
        }
        for (ActivityLevelCode a : values()) {
            if (a.code.equals(code)) {
                return a.tdeeMultiplier;
            }
        }
        return MODERATE.tdeeMultiplier;
    }
}
