package com.farmgame.simulation;

import java.awt.Color;

public enum WeatherType {
    SUNNY("Sunny", new Color(255, 238, 153), 0),
    CLOUDY("Cloudy", new Color(180, 188, 196), 25),
    RAIN("Rain", new Color(117, 160, 222), 65);

    private final String displayName;
    private final Color tint;
    private final int overlayAlpha;

    WeatherType(String displayName, Color tint, int overlayAlpha) {
        this.displayName = displayName;
        this.tint = tint;
        this.overlayAlpha = overlayAlpha;
    }

    public String displayName() {
        return displayName;
    }

    public Color tint() {
        return tint;
    }

    public int overlayAlpha() {
        return overlayAlpha;
    }
}