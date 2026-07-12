package com.ecommerce.dailyhealth.global.common.enums;

public enum VolumeLevel {
    NONE,
    LOW,
    MEDIUM,
    HIGH,
    VERY_HIGH;

    public static VolumeLevel from(long totalVolume) {
        if (totalVolume <= 0)       return NONE;
        if (totalVolume < 5_000)    return LOW;
        if (totalVolume < 15_000)   return MEDIUM;
        if (totalVolume < 30_000)   return HIGH;
        return VERY_HIGH;
    }
}
