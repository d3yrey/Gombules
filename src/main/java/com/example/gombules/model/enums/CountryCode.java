package com.example.gombules.model.enums;

public enum CountryCode {
    AZ("Azerbaijan"),
    TR("Türkiye");

    private String code;
    CountryCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
