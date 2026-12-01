package com.bizmate.model;

public class Store {
    private final String name;
    private final String businessType;

    public Store(String name, String businessType) {
        this.name = name;
        this.businessType = businessType;
    }

    public String getName() {
        return name;
    }

    public String getBusinessType() {
        return businessType;
    }
}
