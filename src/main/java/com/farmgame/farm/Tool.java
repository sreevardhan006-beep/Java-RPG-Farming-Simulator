package com.farmgame.farm;

public enum Tool {
    HAND("Hand", 3, 0),
    HOE("Hoe", 5, 20),
    WATERING_CAN("Watering Can", 4, 25);

    private final String displayName;
    private final int staminaCost;
    private final int price;

    Tool(String displayName, int staminaCost, int price) {
        this.displayName = displayName;
        this.staminaCost = staminaCost;
        this.price = price;
    }

    public String displayName() {
        return displayName;
    }

    public int staminaCost() {
        return staminaCost;
    }

    public int price() {
        return price;
    }
}