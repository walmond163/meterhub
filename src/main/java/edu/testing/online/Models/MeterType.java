package edu.testing.online.Models;

public enum MeterType {
    COLD_WATER("Холодная вода", "💧"),
    HOT_WATER("Горячая вода", "🔥"),
    ELECTRICITY("Электричество", "⚡"),
    HEATING("Отопление", "🔥");

    private final String displayName;
    private final String icon;

    MeterType(String displayName, String icon) {
        this.displayName = displayName;
        this.icon = icon;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getIcon() {
        return icon;
    }
}