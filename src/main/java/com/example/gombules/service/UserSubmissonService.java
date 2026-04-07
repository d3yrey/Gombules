package com.example.gombules.service;

import com.example.gombules.dao.entity.User;
import com.example.gombules.dao.repository.UserRepository;
import com.example.gombules.mapper.UserJsonSupport;
import com.example.gombules.mapper.UserMapper;
import com.example.gombules.model.enums.ActivityLevelCode;
import com.example.gombules.model.enums.GenderCode;
import com.example.gombules.model.enums.GoalCode;
import com.example.gombules.model.request.OngoingUserRequest;
import com.example.gombules.model.request.RegistrationRequest;
import com.example.gombules.model.response.DietPlanResponse;
import com.example.gombules.model.response.DietPlanResponse.*;
import com.example.gombules.model.response.RegistrationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserSubmissonService implements UserSubmissonServiceImpl {

    private final UserRepository  userRepository;
    private final UserMapper      userMapper;
    private final UserValidator   userValidator;
    private final UserJsonSupport userJsonSupport;


    // submit — Qeydiyyat → DB-yə yaz → RegistrationResponse


    @Override
    public RegistrationResponse submit(RegistrationRequest request) throws UserValidationException {
        userValidator.validateRegistrationRequest(request);

        User user = userMapper.toUser(request);
        User saved = userRepository.save(user);

        return new RegistrationResponse(
                saved.getId(),
                saved.getName(),
                saved.getEmail(),
                "Qeydiyyat uğurla tamamlandı."
        );
    }


    // generateDietPlan — DB-dən User-i tap → yenilə → plan hesabla → qaytar

    //diet plan yaratmaq, BMR/TDEE hesablaması, makro və qaydaları qurmaq ucun
    @Override
    public DietPlanResponse generateDietPlan(Long userId, OngoingUserRequest request) throws UserValidationException {
        userValidator.validateOngoingUserRequest(request);

        //  DB-dən istifadəçini tap
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("İstifadəçi tapılmadı: " + userId));

        //  OngoingUserRequest məlumatları ilə User-i yenilə və DB-yə saxla
        userMapper.updateUserFromOngoing(request, user);
        userRepository.save(user);

        //  lazım olan datalar — hamısı istifadəçidən və DB-dən gəlir
        GoalCode     goal      = request.getGoal();
        int          weightKg  = request.getWeightKg();
        int          heightCm  = request.getHeightCm();
        boolean      isMale    = user.getGender() == GenderCode.MALE;
        int          age       = user.getAge();
        List<String> disliked  = request.getDislikedFoods();

        //  BMR → TDEE → gündəlik kalorit
        double bmr            = calculateBMR(isMale, weightKg, heightCm, age);
        double tdeeMultiplier = ActivityLevelCode.tdeeMultiplier(request.getActivityLevel());
        double tdee           = bmr * tdeeMultiplier;
        int    dailyCalories  = adjustCaloriesForGoal(goal, (int) tdee);

        //  Response qur
        Macros  macros = buildMacros(goal, dailyCalories);
        Rules   rules  = buildRules(goal, disliked);
        BMIData bmi    = buildBMI(weightKg, heightCm, goal);

        DietPlanResponse response = new DietPlanResponse();
        response.setDurationWeeks(durationWeeks(goal));
        response.setDailyCalories(dailyCalories);
        response.setMacros(macros);
        response.setRules(rules);
        response.setBmi(bmi);
        response.setSampleMenu(buildSampleMenu(goal, disliked));
        response.setExcludedFoods(disliked);

        return response;
    }
    //bmi ve tdee hesasblamasi logic bilmrem ai yazib

    // =========================================================================
    // BMR — Mifflin-St Jeor
    // Kişi:  10×çəki + 6.25×boy − 5×yaş + 5
    // Qadın: 10×çəki + 6.25×boy − 5×yaş − 161
    // =========================================================================

    private double calculateBMR(boolean isMale, int weightKg, int heightCm, int age) {
        double base = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * age);
        return isMale ? base + 5 : base - 161;
    }

    private int adjustCaloriesForGoal(GoalCode goal, int tdee) {
        return switch (goal) {
            case LOSE_WEIGHT    -> tdee - 500;
            case GAIN_WEIGHT    -> tdee + 500;
            case MUSCLE_GAIN    -> tdee + 300;
            case MAINTAIN,
                 HEALTHY_EATING -> tdee;
        };
    }

    // =========================================================================
    // MAKROLAR — Protein & karbohidrat = 4 kkal/q | Yağ = 9 kkal/q
    // =========================================================================

    private Macros buildMacros(GoalCode goal, int dailyCalories) {
        double proteinRatio, carbRatio, fatRatio;
        switch (goal) {
            case LOSE_WEIGHT -> { proteinRatio = 0.40; carbRatio = 0.30; fatRatio = 0.30; }
            case GAIN_WEIGHT -> { proteinRatio = 0.25; carbRatio = 0.50; fatRatio = 0.25; }
            case MUSCLE_GAIN -> { proteinRatio = 0.35; carbRatio = 0.45; fatRatio = 0.20; }
            default          -> { proteinRatio = 0.30; carbRatio = 0.40; fatRatio = 0.30; }
        }
        Macros macros = new Macros();
        macros.setProteinG((int) (dailyCalories * proteinRatio / 4));
        macros.setCarbsG  ((int) (dailyCalories * carbRatio    / 4));
        macros.setFatG    ((int) (dailyCalories * fatRatio     / 9));
        return macros;
    }

    //rule lar

    private Rules buildRules(GoalCode goal, List<String> dislikedFoods) {
        Rules rules = new Rules();
        switch (goal) {
            case LOSE_WEIGHT -> {
                rules.setEatMore(List.of("Tərəvəz", "Zülal mənbələri", "Su"));
                rules.setReduce(List.of("Şəkər", "Ağ çörək", "Qızardılmış yeməklər"));
                rules.setNotes(List.of("Gündə ən az 2L su için", "Axşam yeməyini 19:00-dan əvvəl yeyin"));
            }
            case GAIN_WEIGHT -> {
                rules.setEatMore(List.of("Karbohidrat", "Sağlam yağlar", "Zülal"));
                rules.setReduce(List.of("Boş kalorili içkilər"));
                rules.setNotes(List.of("Gündə 5-6 dəfə yeyin", "Məşqdən sonra zülal qəbul edin"));
            }
            case MUSCLE_GAIN -> {
                rules.setEatMore(List.of("Yumurta", "Toyuq döşü", "Kvinoa", "Düyü"));
                rules.setReduce(List.of("Yüksək yağlı qida", "Fast food"));
                rules.setNotes(List.of("Məşqdən 30 dəq sonra protein qəbul edin"));
            }
            default -> {
                rules.setEatMore(List.of("Meyvə", "Tərəvəz", "Tam taxıl"));
                rules.setReduce(List.of("İşlənmiş qidalar", "Şəkər"));
                rules.setNotes(List.of("Balanslaşdırılmış qidalanma hədəfinizdir"));
            }
        }
        if (dislikedFoods != null && !dislikedFoods.isEmpty()) {
            List<String> reduce = new ArrayList<>(rules.getReduce());
            reduce.addAll(dislikedFoods);
            rules.setReduce(reduce);
        }
        return rules;
    }

    // =========================================================================
    // BMI = çəki(kq) / boy(m)²
    // =========================================================================

    private BMIData buildBMI(int weightKg, int heightCm, GoalCode goal) {
        double heightM  = heightCm / 100.0;
        double bmiValue = Math.round((weightKg / (heightM * heightM)) * 10.0) / 10.0;

        String category, categoryAz;
        if      (bmiValue < 18.5) { category = "Underweight"; categoryAz = "Arıq"; }
        else if (bmiValue < 25.0) { category = "Normal";      categoryAz = "Normal"; }
        else if (bmiValue < 30.0) { category = "Overweight";  categoryAz = "Artıq çəkili"; }
        else                      { category = "Obese";        categoryAz = "Obez"; }

        double idealMin     = Math.round(18.5 * (heightM * heightM) * 10.0) / 10.0;
        double idealMax     = Math.round(24.9 * (heightM * heightM) * 10.0) / 10.0;
        double weightToLose = Math.round(Math.max(0, weightKg - idealMax) * 10.0) / 10.0;
        double weightToGain = Math.round(Math.max(0, idealMin - weightKg) * 10.0) / 10.0;

        BMIData bmi = new BMIData();
        bmi.setValue(bmiValue);
        bmi.setCategory(category);
        bmi.setCategoryAz(categoryAz);
        bmi.setIdealWeightMin(idealMin);
        bmi.setIdealWeightMax(idealMax);
        bmi.setWeightToLose(weightToLose);
        bmi.setWeightToGain(weightToGain);
        bmi.setAiAdvice(buildBmiAdvice(bmiValue));
        return bmi;
    }

    private List<String> buildBmiAdvice(double bmi) {
        if (bmi < 18.5) return List.of(
                "Çəkinizi artırmaq üçün kalorit artığı ilə qidalanın.",
                "Zülal və karbohidrat qəbulunu artırın."
        );
        if (bmi < 25.0) return List.of(
                "BMI-niz normaldır, mövcud vərdişlərinizi davam etdirin.",
                "Müntəzəm idman sağlığınızı qoruyacaq."
        );
        if (bmi < 30.0) return List.of(
                "Kalorit kəsiri ilə tədricən çəki itkisi hədəfləyin.",
                "Kardio məşqləri faydalı olacaq."
        );
        return List.of(
                "Bir həkim və ya diyetoloq ilə məsləhətləşməyi tövsiyə edirik.",
                "Tədricən kalorit azaldın, sürətli pəhrizlərdən çəkinin."
        );
    }

    // =========================================================================
    // NÜMUNƏ MENYU — 7 günlük
    // =========================================================================

    private List<DayMenu> buildSampleMenu(GoalCode goal, List<String> disliked) {
        List<DayMenu> menu = new ArrayList<>();

        String[][] rawMenu = switch (goal) {
            case LOSE_WEIGHT -> new String[][]{
                    {"Yulaf ezmesi + giləmeyvə",    "Suda bişirin, şəkərsiz",
                            "Toyuq döşü + tərəvəz salatı", "Zeytun yağı ilə",
                            "Buxarda balıq + brokoli",      "Az duzla",
                            "Alma + bir ovuc badam",         "Gecə yeməyi yeməyin"},
                    {"Yumurta + pomidor",            "Qaynadılmış",
                            "Mercimek çorbası",             "Az yağlı",
                            "Hindi əti + yaşıl salat",      "Limon sousu",
                            "Kefir",                        "Soyuq içməyin"},
                    {"Greek yoqurtu + meyvə",        "Şəkərsiz",
                            "Tuna salatı",                  "Zeytun yağı ilə",
                            "Fırında toyuq + tərəvəz",      "200°C, 30 dəq",
                            "Selery + hummus",              "Az miqdar"},
                    {"Tam taxıl çörəyi + avokado",   "İncə dilim",
                            "Noxud şorbası",                "Az duzla",
                            "Buxarda qızıl balıq",          "Limon əlavə edin",
                            "Armud",                        "Axşam bar yox"},
                    {"Süzme peynir + xiyar",         "Şəkərsiz",
                            "Kök + zeytun salatı",          "Sirkə ilə",
                            "Fırında bildirçin",            "Ədviyatlı",
                            "Badam südü",                   "Şəkərsiz"},
                    {"Yulaf + banan",                "Az bal əlavə et",
                            "Göy soğanlı omlet",            "1 yumurta",
                            "Buğda + tərəvəz",             "Tam buğda",
                            "Kivi",                         "C vitamini"},
                    {"Çovdar çörəyi + kəsmik",       "Az yağlı",
                            "Tərəvəz salatı + ton balığı",  "Zeytun yağı",
                            "Sobada kefal",                 "Duzlu limon",
                            "Kakao + süd (şəkərsiz)",       "Yatmazdan 1 saat əvvəl"}
            };

            case GAIN_WEIGHT, MUSCLE_GAIN -> new String[][]{
                    {"Yulaf + banan + fındıq yağı",  "3 xörək qaşığı fındıq yağı",
                            "Makarna + toyuq + pomidor",     "Tam buğda makarna",
                            "Düyü + ət + tərəvəz",          "Qırmızı ət",
                            "Protein kokteyli + badam",      "Məşqdən sonra"},
                    {"4 yumurta + tam çörək",        "Qarışıq omlet",
                            "Kvinoa + losos",               "Limon ilə",
                            "Fırında toyuq baldırı + kartof","Dəri ilə",
                            "Kəsmik + bal",                 "Axşam snack"},
                    {"Süd + muesli + meyvə",         "Tam yağlı süd",
                            "Ət şorbası + çörək",           "Ağ çörək",
                            "Çevik + düyü + tərəvəz",       "Zeytun yağlı",
                            "Yerfıstığı yağı + kraker",     "2 xörək qaşığı"},
                    {"Pancake + ağcaqayın şərbəti",  "Yulaf unlu",
                            "Hindi ət burger",              "Tam buğda bun",
                            "Spagetti bolonez",             "Qırmızı ət",
                            "Avokado + çörək",              "Zeytun yağı"},
                    {"Protein-li smoothie",          "Süd + banan + protein tozu",
                            "Toyuq wrap + tərəvəz",         "Tam buğda lavaş",
                            "Somonlu makarna",              "Krema sousu",
                            "Qarışıq qoz-fındıq",           "1 ovuc"},
                    {"Yumurta + pendir + çörək",     "Ağır səhər yeməyi",
                            "Noxud + ət güveç",             "Dərin qab",
                            "Fırında köft + kartof",        "Ədviyatlı",
                            "Protein bar",                  "Məşqdən sonra"},
                    {"Tam taxıl kasha + süd",        "Yulaf və ya qarabaşaq",
                            "Tuna sandwich",                "Tam buğda çörək",
                            "Bifşteks + brokoli + kartof",  "Orta bişmiş",
                            "Süd + muz kokteyli",           "Yatmazdan əvvəl"}
            };

            default -> new String[][]{
                    {"Yulaf + meyvə",               "Şəkərsiz",
                            "Toyuq salatı",                "Zeytun yağı",
                            "Tərəvəzli şorba",             "Az duz",
                            "Alma",                         "Təzə"},
                    {"Yumurta + çörək",             "Qaynadılmış",
                            "Kvinoa + tərəvəz",            "Rəngli tərəvəz",
                            "Balıq + salat",               "Limon",
                            "Kefir",                        "Axşam"},
                    {"Greek yoqurtu",               "Şəkərsiz",
                            "Mercimek şorbası",            "Az yağlı",
                            "Fırında toyuq",               "Ədviyatlı",
                            "Badam",                        "1 ovuc"},
                    {"Tam çörək + avokado",         "İncə",
                            "Noxud salatı",               "Sirkə ilə",
                            "Buxarda balıq",               "Duzlu limon",
                            "Armud",                        "Təzə"},
                    {"Kəsmik + xiyar",             "Şəkərsiz",
                            "Tərəvəz güveç",              "Az yağlı",
                            "Bildirçin + salat",           "Yaşıl salat",
                            "Banan",                        "Gün ortası"},
                    {"Muesli + süd",               "Tam yağlı",
                            "Göbələk şorbası",            "Az krem",
                            "Toyuq + brokoli",            "Buxarda",
                            "Kivi",                         "C vitamini"},
                    {"Çovdar çörəyi + pendir",     "Az yağlı pendir",
                            "Tuna + xiyar salatı",        "Zeytun yağı",
                            "Tərəvəzli omlet",            "2 yumurta",
                            "Kakao (şəkərsiz)",            "Gecə içkisi"}
            };
        };

        for (int i = 0; i < rawMenu.length; i++) {
            String[] d = rawMenu[i];
            Meals meals = new Meals();
            meals.setBreakfast(d[0]);            meals.setBreakfastInstruction(d[1]);
            meals.setLunch(d[2]);                meals.setLunchInstruction(d[3]);
            meals.setDinner(d[4]);               meals.setDinnerInstruction(d[5]);
            meals.setSnack(d[6]);                meals.setSnackInstruction(d[7]);

            DayMenu dayMenu = new DayMenu();
            dayMenu.setDay(i + 1);
            dayMenu.setMeals(meals);
            menu.add(dayMenu);
        }
        return menu;
    }

    // =========================================================================
    // KÖMƏKÇI
    // =========================================================================

    private int durationWeeks(GoalCode goal) {
        return switch (goal) {
            case LOSE_WEIGHT -> 12;
            case GAIN_WEIGHT -> 10;
            case MUSCLE_GAIN -> 16;
            default          -> 4;
        };
    }
}