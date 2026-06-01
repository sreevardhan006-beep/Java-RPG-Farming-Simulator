package com.farmgame.simulation;

import java.io.Serializable;

public final class TimeManager {
    private static final int MINUTES_PER_DAY = 24 * 60;

    private final int framesPerMinute;
    private int frameCounter;
    private int minuteOfDay;
    private int dayNumber;

    public TimeManager() {
        this(10, 1, 360);
    }

    public TimeManager(int framesPerMinute, int dayNumber, int minuteOfDay) {
        this.framesPerMinute = Math.max(1, framesPerMinute);
        this.dayNumber = Math.max(1, dayNumber);
        this.minuteOfDay = Math.max(0, Math.min(MINUTES_PER_DAY - 1, minuteOfDay));
    }

    public TimeAdvanceResult tickFrame() {
        frameCounter++;
        if (frameCounter < framesPerMinute) {
            return new TimeAdvanceResult(false, false, false);
        }

        frameCounter = 0;
        int previousHour = getHour();
        minuteOfDay++;
        if (minuteOfDay >= MINUTES_PER_DAY) {
            minuteOfDay = MINUTES_PER_DAY - 1;
            return new TimeAdvanceResult(true, previousHour != getHour(), true);
        }

        return new TimeAdvanceResult(true, previousHour != getHour(), false);
    }

    public void advanceToNextMorning() {
        dayNumber++;
        minuteOfDay = 360;
        frameCounter = 0;
    }

    public int getDayNumber() {
        return dayNumber;
    }

    public int getMinuteOfDay() {
        return minuteOfDay;
    }

    public int getHour() {
        return minuteOfDay / 60;
    }

    public int dayNumber() {
        return dayNumber;
    }

    public int getMinute() {
        return minuteOfDay % 60;
    }

    public String getFormattedTime() {
        return String.format("%02d:%02d", getHour(), getMinute());
    }

    public String getDayLabel() {
        return "Day " + dayNumber;
    }

    public State snapshot() {
        return new State(frameCounter, minuteOfDay, dayNumber);
    }

    public void restore(State state) {
        frameCounter = Math.max(0, state.frameCounter());
        minuteOfDay = Math.max(0, Math.min(MINUTES_PER_DAY - 1, state.minuteOfDay()));
        dayNumber = Math.max(1, state.dayNumber());
    }

    public record State(int frameCounter, int minuteOfDay, int dayNumber) implements Serializable {
        private static final long serialVersionUID = 1L;
    }

    public boolean isNight() {
        int hour = getHour();
        return hour < 6 || hour >= 19;
    }

    public int getNightOverlayAlpha() {
        int hour = getHour();
        int minute = getMinute();
        int totalMinutes = hour * 60 + minute;

        if (totalMinutes < 300) {
            return 170;
        }
        if (totalMinutes < 360) {
            return 170 - (int) (((totalMinutes - 300) / 60.0) * 120);
        }
        if (totalMinutes < 1080) {
            return 0;
        }
        if (totalMinutes < 1140) {
            return (int) (((totalMinutes - 1080) / 60.0) * 70);
        }
        if (totalMinutes < 1260) {
            return 70 + (int) (((totalMinutes - 1140) / 120.0) * 80);
        }
        return 150;
    }
}