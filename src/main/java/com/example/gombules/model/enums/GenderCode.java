package com.example.gombules.model.enums;

public enum GenderCode {
    MALE("Male"),
    FEMALE("Female");

    private String code;
    GenderCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
