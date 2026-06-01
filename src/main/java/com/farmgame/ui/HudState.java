package com.farmgame.ui;

public final class HudState {
    private String timeLabel = "06:00";
    private String dayLabel = "Day 1";
    private String seasonLabel = "Spring 1/7";
    private String weatherLabel = "Sunny";
    private String staminaLabel = "100/100";
    private String toolLabel = "Hand";
    private String itemLabel = "None";
    private String messageLabel = "";

    public String timeLabel() {
        return timeLabel;
    }

    public String dayLabel() {
        return dayLabel;
    }

    public String seasonLabel() {
        return seasonLabel;
    }

    public String weatherLabel() {
        return weatherLabel;
    }

    public String staminaLabel() {
        return staminaLabel;
    }

    public String toolLabel() {
        return toolLabel;
    }

    public String itemLabel() {
        return itemLabel;
    }

    public String messageLabel() {
        return messageLabel;
    }

    public void setTimeLabel(String timeLabel) {
        this.timeLabel = timeLabel;
    }

    public void setDayLabel(String dayLabel) {
        this.dayLabel = dayLabel;
    }

    public void setSeasonLabel(String seasonLabel) {
        this.seasonLabel = seasonLabel;
    }

    public void setWeatherLabel(String weatherLabel) {
        this.weatherLabel = weatherLabel;
    }

    public void setStaminaLabel(String staminaLabel) {
        this.staminaLabel = staminaLabel;
    }

    public void setToolLabel(String toolLabel) {
        this.toolLabel = toolLabel;
    }

    public void setItemLabel(String itemLabel) {
        this.itemLabel = itemLabel;
    }

    public void setMessageLabel(String messageLabel) {
        this.messageLabel = messageLabel;
    }
}