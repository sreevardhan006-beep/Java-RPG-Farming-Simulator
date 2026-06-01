package com.farmgame.effects;

import java.awt.Color;

final class EffectParticle {
    private double x;
    private double y;
    private double velocityX;
    private double velocityY;
    private int life;
    private final Color color;

    EffectParticle(double x, double y, double velocityX, double velocityY, int life, Color color) {
        this.x = x;
        this.y = y;
        this.velocityX = velocityX;
        this.velocityY = velocityY;
        this.life = life;
        this.color = color;
    }

    void update() {
        x += velocityX;
        y += velocityY;
        velocityY += 0.03;
        velocityX *= 0.96;
        velocityY *= 0.98;
        life--;
    }

    boolean isAlive() {
        return life > 0;
    }

    double x() {
        return x;
    }

    double y() {
        return y;
    }

    int alpha() {
        return Math.max(0, Math.min(255, life * 16));
    }

    Color color() {
        return color;
    }
}