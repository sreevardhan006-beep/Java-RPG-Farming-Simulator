package com.farmgame.tiles;

import java.awt.Color;

public enum TileType {
    GRASS(new Color(92, 140, 74), new Color(70, 110, 56)),
    SOIL(new Color(118, 84, 52), new Color(92, 62, 36)),
    HOUSE_FLOOR(new Color(162, 138, 102), new Color(128, 100, 70));

    private final Color baseColor;
    private final Color accentColor;

    TileType(Color baseColor, Color accentColor) {
        this.baseColor = baseColor;
        this.accentColor = accentColor;
    }

    public Color baseColor() {
        return baseColor;
    }

    public Color accentColor() {
        return accentColor;
    }
}