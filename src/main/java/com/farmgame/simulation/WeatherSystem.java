package com.farmgame.simulation;

import java.awt.Color;
import java.awt.Graphics2D;
import java.io.Serializable;
import java.util.Random;

public final class WeatherSystem {
    private WeatherType currentWeather = WeatherType.SUNNY;

    public WeatherType currentWeather() {
        return currentWeather;
    }

    public boolean isRaining() {
        return currentWeather == WeatherType.RAIN;
    }

    public String getLabel() {
        return currentWeather.displayName();
    }

    public State snapshot() {
        return new State(currentWeather);
    }

    public void restore(State state) {
        currentWeather = state.currentWeather();
    }

    public void rollForNextDay(Season season, Random random) {
        int roll = random.nextInt(100);
        switch (season) {
            case SPRING -> currentWeather = roll < 30 ? WeatherType.RAIN : roll < 60 ? WeatherType.CLOUDY : WeatherType.SUNNY;
            case SUMMER -> currentWeather = roll < 15 ? WeatherType.RAIN : roll < 45 ? WeatherType.CLOUDY : WeatherType.SUNNY;
            case FALL -> currentWeather = roll < 25 ? WeatherType.RAIN : roll < 55 ? WeatherType.CLOUDY : WeatherType.SUNNY;
            case WINTER -> currentWeather = roll < 35 ? WeatherType.RAIN : roll < 70 ? WeatherType.CLOUDY : WeatherType.SUNNY;
        }
    }

    public record State(WeatherType currentWeather) implements Serializable {
        private static final long serialVersionUID = 1L;
    }

    public void applyAtmosphere(Graphics2D g2, int width, int height) {
        if (currentWeather == WeatherType.SUNNY) {
            return;
        }

        g2.setColor(new Color(80, 90, 110, currentWeather.overlayAlpha()));
        g2.fillRect(0, 0, width, height);

        if (currentWeather == WeatherType.RAIN) {
            g2.setColor(new Color(210, 225, 255, 100));
            for (int x = -height; x < width + height; x += 24) {
                g2.drawLine(x, 0, x + height / 2, height);
            }
        }
    }
}