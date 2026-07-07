package com.module_2_5.example.entity;

public enum FileStatus {
    ACTIVE,
    ARCHIVED;

    public String getName(){
        return this.name();
    }
}
