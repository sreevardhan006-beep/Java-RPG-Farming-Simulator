package com.farmgame.simulation;

import java.io.Serializable;

public final class SeasonManager {
    private static final int DAYS_PER_SEASON = 7;

    private Season currentSeason = Season.SPRING;
    private int dayOfSeason = 1;

    public Season currentSeason() {
        return currentSeason;
    }

    public int dayOfSeason() {
        return dayOfSeason;
    }

    public String getLabel() {
        return currentSeason.displayName() + " " + dayOfSeason + "/" + DAYS_PER_SEASON;
    }

    public void advanceDay() {
        dayOfSeason++;
        if (dayOfSeason > DAYS_PER_SEASON) {
            dayOfSeason = 1;
            currentSeason = currentSeason.next();
        }
    }

    public State snapshot() {
        return new State(currentSeason, dayOfSeason);
    }

    public void restore(State state) {
        currentSeason = state.currentSeason();
        dayOfSeason = Math.max(1, Math.min(DAYS_PER_SEASON, state.dayOfSeason()));
    }

    public record State(Season currentSeason, int dayOfSeason) implements Serializable {
        private static final long serialVersionUID = 1L;
    }
}