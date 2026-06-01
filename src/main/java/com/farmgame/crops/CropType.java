package com.farmgame.crops;

import com.farmgame.simulation.Season;

import java.awt.Color;
import java.util.EnumSet;
import java.util.Set;

public enum CropType {
    TURNIP("Turnip", 2, 4, 7, EnumSet.of(Season.SPRING, Season.FALL), new Color(62, 135, 76), new Color(147, 219, 129)),
    CARROT("Carrot", 3, 6, 10, EnumSet.of(Season.SPRING, Season.SUMMER), new Color(66, 151, 73), new Color(250, 141, 54)),
    POTATO("Potato", 4, 8, 13, EnumSet.of(Season.FALL, Season.WINTER), new Color(74, 117, 67), new Color(198, 171, 109)),
    LETTUCE("Lettuce", 2, 5, 9, EnumSet.of(Season.SPRING, Season.SUMMER), new Color(76, 153, 118), new Color(190, 235, 149)),
    STRAWBERRY("Strawberry", 4, 11, 19, EnumSet.of(Season.SPRING), new Color(155, 74, 118), new Color(240, 106, 125)),
    CORN("Corn", 5, 15, 26, EnumSet.of(Season.SUMMER, Season.FALL), new Color(188, 160, 75), new Color(255, 225, 101)),
    PUMPKIN("Pumpkin", 6, 19, 34, EnumSet.of(Season.FALL), new Color(164, 102, 45), new Color(247, 147, 42));

    private final String displayName;
    private final int daysRequiredToMature;
    private final int seedPrice;
    private final int sellPrice;
    private final Set<Season> availableSeasons;
    private final Color stemColor;
    private final Color bloomColor;

    CropType(String displayName, int daysRequiredToMature, int seedPrice, int sellPrice, Set<Season> availableSeasons, Color stemColor, Color bloomColor) {
        this.displayName = displayName;
        this.daysRequiredToMature = daysRequiredToMature;
        this.seedPrice = seedPrice;
        this.sellPrice = sellPrice;
        this.availableSeasons = Set.copyOf(availableSeasons);
        this.stemColor = stemColor;
        this.bloomColor = bloomColor;
    }

    public String displayName() {
        return displayName;
    }

    public int daysRequiredToMature() {
        return daysRequiredToMature;
    }

    public int seedPrice() {
        return seedPrice;
    }

    public int sellPrice() {
        return sellPrice;
    }

    public boolean isAvailableIn(Season season) {
        return availableSeasons.contains(season);
    }

    public Set<Season> availableSeasons() {
        return Set.copyOf(availableSeasons);
    }

    public Color stemColor() {
        return stemColor;
    }

    public Color bloomColor() {
        return bloomColor;
    }
}