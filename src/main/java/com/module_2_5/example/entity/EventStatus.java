package com.module_2_5.example.entity;

public enum EventStatus {
    CREATED, UPDATED, DELETED;

    public String getName() {
        return this.name();
    }
}
