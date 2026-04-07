package com.example.gombules.service;

import com.example.gombules.model.request.OngoingUserRequest;
import com.example.gombules.model.request.RegistrationRequest;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class UserValidator {

    //qeydiyyat
    public void validateRegistrationRequest(RegistrationRequest request) throws UserValidationException {
        List<String> errors = new ArrayList<>();

        if (request.getFullName() == null || request.getFullName().isBlank()) {
            errors.add("Ad-soyad boş ola bilməz.");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            errors.add("Email boş ola bilməz.");
        }
        if (request.getPhone() == null || request.getPhone().isBlank()) {
            errors.add("Telefon nömrəsi boş ola bilməz.");
        }
        if (request.getAge() == null || request.getAge() < 1 || request.getAge() > 120) {
            errors.add("Yaş 1-120 arasında olmalıdır.");
        }
        if (request.getGender() == null) {
            errors.add("Cins seçilməlidir.");
        }
        if (request.getCountry() == null) {
            errors.add("Ölkə seçilməlidir.");
        }

        if (!errors.isEmpty()) {
            throw new UserValidationException(errors);
        }
    }

    //diyet plan
    public void validateOngoingUserRequest(OngoingUserRequest request) throws UserValidationException {
        List<String> errors = new ArrayList<>();

        if (request.getGoal() == null) {
            errors.add("Hədəf (goal) seçilməlidir.");
        }
        if (request.getWeightKg() == null || request.getWeightKg() < 20 || request.getWeightKg() > 300) {
            errors.add("Çəki 20-300 kq arasında olmalıdır.");
        }
        if (request.getHeightCm() == null || request.getHeightCm() < 100 || request.getHeightCm() > 250) {
            errors.add("Boy 100-250 sm arasında olmalıdır.");
        }
        if (request.getActivityLevel() == null || request.getActivityLevel().isBlank()) {
            errors.add("Aktivlik səviyyəsi boş ola bilməz.");
        }
        if (request.getMotivationLevel() == null || request.getMotivationLevel().isBlank()) {
            errors.add("Motivasiya səviyyəsi boş ola bilməz.");
        }
        if (request.getHealthNotes() == null || request.getHealthNotes().isBlank()) {
            errors.add("Sağlamlıq qeydləri boş ola bilməz.");
        }

        if (!errors.isEmpty()) {
            throw new UserValidationException(errors);
        }
    }
}