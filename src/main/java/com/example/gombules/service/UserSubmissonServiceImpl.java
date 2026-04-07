package com.example.gombules.service;

import com.example.gombules.model.request.OngoingUserRequest;
import com.example.gombules.model.request.RegistrationRequest;
import com.example.gombules.model.response.DietPlanResponse;
import com.example.gombules.model.response.RegistrationResponse;

public interface UserSubmissonServiceImpl {

    //istifadəçini qeydiyyatdan keçirir.
    RegistrationResponse submit(RegistrationRequest request) throws UserValidationException;

    //diyet planı hesablayır.
    DietPlanResponse generateDietPlan(Long userId, OngoingUserRequest request) throws UserValidationException;
}