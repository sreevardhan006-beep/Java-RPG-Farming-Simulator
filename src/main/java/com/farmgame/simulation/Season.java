package com.farmgame.simulation;

import java.awt.Color;

public enum Season {
    SPRING("Spring", 1.0, new Color(106, 171, 104)),
    SUMMER("Summer", 1.1, new Color(131, 183, 97)),
    FALL("Fall", 1.0, new Color(196, 140, 82)),
    WINTER("Winter", 0.75, new Color(178, 197, 218));

    private final String displayName;
    private final double growthMultiplier;
    private final Color tint;

    Season(String displayName, double growthMultiplier, Color tint) {
        this.displayName = displayName;
        this.growthMultiplier = growthMultiplier;
        this.tint = tint;
    }

    public String displayName() {
        return displayName;
    }

    public double growthMultiplier() {
        return growthMultiplier;
    }

    public Color tint() {
        return tint;
    }

    public Season next() {
        return switch (this) {
            case SPRING -> SUMMER;
            case SUMMER -> FALL;
            case FALL -> WINTER;
            case WINTER -> SPRING;
        };
    }
}