package com.farmgame.entities;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public abstract class Entity {
    protected int worldX;
    protected int worldY;
    protected double renderWorldX;
    protected double renderWorldY;
    protected int speed;
    protected String direction = "down";
    protected int spriteNum = 1;
    protected int spriteCounter = 0;
    protected final Rectangle solidArea = new Rectangle(8, 16, 16, 16);
    protected BufferedImage up1;
    protected BufferedImage up2;
    protected BufferedImage down1;
    protected BufferedImage down2;
    protected BufferedImage left1;
    protected BufferedImage left2;
    protected BufferedImage right1;
    protected BufferedImage right2;

    public int getWorldX() {
        return worldX;
    }

    public int getWorldY() {
        return worldY;
    }

    public String getDirection() {
        return direction;
    }

    public int getScreenX(int cameraX) {
        return (int) Math.round(renderWorldX) - cameraX;
    }

    public int getScreenY(int cameraY) {
        return (int) Math.round(renderWorldY) - cameraY;
    }

    public int getTileX() {
        return worldX / 32;
    }

    public int getTileY() {
        return worldY / 32;
    }

    public Rectangle getSolidArea() {
        return solidArea;
    }

    protected void setSprites(BufferedImage up1, BufferedImage up2, BufferedImage down1, BufferedImage down2,
                              BufferedImage left1, BufferedImage left2, BufferedImage right1, BufferedImage right2) {
        this.up1 = up1;
        this.up2 = up2;
        this.down1 = down1;
        this.down2 = down2;
        this.left1 = left1;
        this.left2 = left2;
        this.right1 = right1;
        this.right2 = right2;
    }

    protected void updateAnimation(boolean moving) {
        if (!moving) {
            spriteNum = 1;
            spriteCounter = 0;
            return;
        }

        spriteCounter++;
        if (spriteCounter > 12) {
            spriteNum = spriteNum == 1 ? 2 : 1;
            spriteCounter = 0;
        }
    }

    protected void syncRenderPosition() {
        if (renderWorldX == 0 && renderWorldY == 0) {
            renderWorldX = worldX;
            renderWorldY = worldY;
            return;
        }

        renderWorldX += (worldX - renderWorldX) * 0.35;
        renderWorldY += (worldY - renderWorldY) * 0.35;
    }

    public void draw(Graphics2D g2, int cameraX, int cameraY) {
        BufferedImage image = getCurrentSprite();
        if (image != null) {
            g2.drawImage(image, getScreenX(cameraX), getScreenY(cameraY), 32, 32, null);
        }
    }

    private BufferedImage getCurrentSprite() {
        return switch (direction) {
            case "up" -> spriteNum == 1 ? up1 : up2;
            case "down" -> spriteNum == 1 ? down1 : down2;
            case "left" -> spriteNum == 1 ? left1 : left2;
            case "right" -> spriteNum == 1 ? right1 : right2;
            default -> down1;
        };
    }
}