package com.example.gombules.model.response;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class DietPlanResponse {

    private int durationWeeks;
    private int dailyCalories;
    private Macros macros;
    private Rules rules;
    private List<String> excludedFoods = new ArrayList<>();
    private List<DayMenu> sampleMenu = new ArrayList<>();
    private BMIData bmi;

    //inner classdi bu
    @Data
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static class BMIData {
        private double value;
        private String category;
        private String categoryAz;
        private double idealWeightMin;
        private double idealWeightMax;
        private double weightToLose;
        private double weightToGain;
        private List<String> aiAdvice = new ArrayList<>();
    }

    @Data
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static class Macros {
        private int proteinG;
        private int carbsG;
        private int fatG;


    }

    @Data
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static class Rules {
        private List<String> eatMore = new ArrayList<>();
        private List<String> reduce = new ArrayList<>();
        private List<String> notes = new ArrayList<>();

    }

    @Data
    public static class DayMenu {
        private int day;
        private Meals meals;
    }

    @Data
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static class Meals {
        private String breakfast;
        private String breakfastInstruction;
        private String lunch;
        private String lunchInstruction;
        private String dinner;
        private String dinnerInstruction;
        private String snack;
        private String snackInstruction;


    }
}
