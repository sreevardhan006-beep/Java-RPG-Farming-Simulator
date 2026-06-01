package com.farmgame.entities;

import com.farmgame.tiles.TileManager;
import com.farmgame.input.KeyHandler;
import com.farmgame.save.PlayerState;

import java.awt.Color;
import java.awt.Rectangle;

public final class Player extends Entity {
    private static final int TILE_SIZE = 32;
    private static final int HITBOX_PADDING = 8;

    public Player(int tileX, int tileY) {
        worldX = tileX * TILE_SIZE;
        worldY = tileY * TILE_SIZE;
        renderWorldX = worldX;
        renderWorldY = worldY;
        speed = 4;
        solidArea.setBounds(HITBOX_PADDING, HITBOX_PADDING * 2, 16, 14);

        setSprites(
            SpriteLoader.loadSprite("/sprites/player/up/up_1.png", new Color(86, 124, 184), new Color(212, 227, 255), "player", 1),
            SpriteLoader.loadSprite("/sprites/player/up/up_2.png", new Color(86, 124, 184), new Color(212, 227, 255), "player", 2),
            SpriteLoader.loadSprite("/sprites/player/down/down_1.png", new Color(74, 111, 166), new Color(205, 220, 255), "player", 1),
            SpriteLoader.loadSprite("/sprites/player/down/down_2.png", new Color(74, 111, 166), new Color(205, 220, 255), "player", 2),
            SpriteLoader.loadSprite("/sprites/player/left/left_1.png", new Color(69, 104, 159), new Color(200, 214, 249), "player", 1),
            SpriteLoader.loadSprite("/sprites/player/left/left_2.png", new Color(69, 104, 159), new Color(200, 214, 249), "player", 2),
            SpriteLoader.loadSprite("/sprites/player/right/right_1.png", new Color(69, 104, 159), new Color(200, 214, 249), "player", 1),
            SpriteLoader.loadSprite("/sprites/player/right/right_2.png", new Color(69, 104, 159), new Color(200, 214, 249), "player", 2)
        );
    }

    public boolean update(KeyHandler keyHandler, TileManager tileManager) {
        boolean moving = false;

        if (keyHandler.leftPressed()) {
            direction = "left";
            if (!collides(tileManager, worldX - speed, worldY)) {
                worldX -= speed;
            }
            moving = true;
        }
        if (keyHandler.rightPressed()) {
            direction = "right";
            if (!collides(tileManager, worldX + speed, worldY)) {
                worldX += speed;
            }
            moving = true;
        }
        if (keyHandler.upPressed()) {
            direction = "up";
            if (!collides(tileManager, worldX, worldY - speed)) {
                worldY -= speed;
            }
            moving = true;
        }
        if (keyHandler.downPressed()) {
            direction = "down";
            if (!collides(tileManager, worldX, worldY + speed)) {
                worldY += speed;
            }
            moving = true;
        }

        updateAnimation(moving);
        syncRenderPosition();
        return moving;
    }

    public int getInteractionTileX() {
        return switch (direction) {
            case "left" -> (worldX + solidArea.x) / TILE_SIZE - 1;
            case "right" -> (worldX + solidArea.x) / TILE_SIZE + 1;
            default -> (worldX + solidArea.x) / TILE_SIZE;
        };
    }

    public int getInteractionTileY() {
        return switch (direction) {
            case "up" -> (worldY + solidArea.y) / TILE_SIZE - 1;
            case "down" -> (worldY + solidArea.y) / TILE_SIZE + 1;
            default -> (worldY + solidArea.y) / TILE_SIZE;
        };
    }

    private boolean collides(TileManager tileManager, int nextWorldX, int nextWorldY) {
        Rectangle collisionBox = new Rectangle(
            nextWorldX + solidArea.x,
            nextWorldY + solidArea.y,
            solidArea.width,
            solidArea.height
        );
        return tileManager.isCollisionAt(collisionBox.x, collisionBox.y, collisionBox.width, collisionBox.height);
    }

    public Color tint() {
        return new Color(74, 111, 166);
    }

    public PlayerState snapshot() {
        return new PlayerState(worldX, worldY, direction);
    }

    public void restore(PlayerState state) {
        worldX = state.worldX();
        worldY = state.worldY();
        renderWorldX = worldX;
        renderWorldY = worldY;
        direction = state.direction();
        spriteNum = 1;
        spriteCounter = 0;
    }
}