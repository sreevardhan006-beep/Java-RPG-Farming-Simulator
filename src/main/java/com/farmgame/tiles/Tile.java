package com.farmgame.tiles;

import java.awt.image.BufferedImage;

public final class Tile {
    private BufferedImage image;
    private boolean collision;

    public BufferedImage image() {
        return image;
    }

    public void setImage(BufferedImage image) {
        this.image = image;
    }

    public boolean collision() {
        return collision;
    }

    public void setCollision(boolean collision) {
        this.collision = collision;
    }
}