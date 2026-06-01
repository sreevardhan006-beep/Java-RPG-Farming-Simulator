package com.farmgame.effects;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public final class EffectsManager {
    private final List<EffectParticle> particles = new ArrayList<>();
    private final Random random = new Random();
    private int screenShakeFrames;
    private int screenShakeStrength;
    private int flashAlpha;
    private Color flashColor = new Color(255, 255, 255);

    public void update() {
        Iterator<EffectParticle> iterator = particles.iterator();
        while (iterator.hasNext()) {
            EffectParticle particle = iterator.next();
            particle.update();
            if (!particle.isAlive()) {
                iterator.remove();
            }
        }

        if (screenShakeFrames > 0) {
            screenShakeFrames--;
        }

        if (flashAlpha > 0) {
            flashAlpha = Math.max(0, flashAlpha - 18);
        }
    }

    public void draw(Graphics2D g2) {
        // Iterate over a snapshot to avoid ConcurrentModificationException
        for (EffectParticle particle : new ArrayList<>(particles)) {
            g2.setColor(new Color(particle.color().getRed(), particle.color().getGreen(), particle.color().getBlue(), particle.alpha()));
            g2.fillOval((int) Math.round(particle.x()), (int) Math.round(particle.y()), 4, 4);
        }
    }

    public int offsetX() {
        if (screenShakeFrames <= 0) {
            return 0;
        }
        return random.nextInt(screenShakeStrength * 2 + 1) - screenShakeStrength;
    }

    public int offsetY() {
        if (screenShakeFrames <= 0) {
            return 0;
        }
        return random.nextInt(screenShakeStrength * 2 + 1) - screenShakeStrength;
    }

    public boolean hasFlash() {
        return flashAlpha > 0;
    }

    public Color flashColor() {
        return flashColor;
    }

    public int flashAlpha() {
        return flashAlpha;
    }

    public void flash(Color color, int alpha) {
        flashColor = color;
        flashAlpha = Math.max(flashAlpha, Math.min(255, alpha));
    }

    public void shake(int strength, int frames) {
        screenShakeStrength = Math.max(screenShakeStrength, strength);
        screenShakeFrames = Math.max(screenShakeFrames, frames);
    }

    public void spawnBurst(double centerX, double centerY, Color color, int count) {
        for (int index = 0; index < count; index++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double speed = 0.8 + random.nextDouble() * 1.8;
            double velocityX = Math.cos(angle) * speed;
            double velocityY = Math.sin(angle) * speed - 0.5;
            particles.add(new EffectParticle(centerX, centerY, velocityX, velocityY, 16 + random.nextInt(10), color));
        }
    }

    public void spawnDust(Point point, Color color) {
        spawnBurst(point.x, point.y, color, 10);
    }

    public void spawnWater(Point point) {
        spawnBurst(point.x, point.y, new Color(102, 171, 255), 12);
    }

    public void spawnHarvest(Point point) {
        spawnBurst(point.x, point.y, new Color(248, 217, 95), 14);
    }
}