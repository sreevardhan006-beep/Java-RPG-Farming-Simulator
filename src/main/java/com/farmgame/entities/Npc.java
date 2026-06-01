package com.farmgame.entities;

import com.farmgame.npc.DialogueContext;
import com.farmgame.npc.DialogueNode;
import com.farmgame.simulation.TimeManager;

public abstract class Npc extends Entity {
    private static final int TILE_SIZE = 32;

    private final String name;
    private final int interactionRange;
    private int relationship;

    protected Npc(int tileX, int tileY, String name, int interactionRange) {
        this.name = name;
        this.interactionRange = interactionRange;
        worldX = tileX * TILE_SIZE;
        worldY = tileY * TILE_SIZE;
        renderWorldX = worldX;
        renderWorldY = worldY;
    }

    public String name() {
        return name;
    }

    public int interactionRange() {
        return interactionRange;
    }

    public int relationship() {
        return relationship;
    }

    public void adjustRelationship(int amount) {
        relationship = Math.max(0, relationship + amount);
    }

    public void restoreState(int worldX, int worldY, String direction, int relationship) {
        this.worldX = worldX;
        this.worldY = worldY;
        this.renderWorldX = worldX;
        this.renderWorldY = worldY;
        this.direction = direction;
        this.relationship = Math.max(0, relationship);
    }

    public String npcType() {
        return getClass().getSimpleName();
    }

    public boolean canInteractWith(int playerTileX, int playerTileY) {
        return Math.abs(playerTileX - getTileX()) <= interactionRange && Math.abs(playerTileY - getTileY()) <= interactionRange;
    }

    public abstract void update(TimeManager timeManager);

    public abstract DialogueNode startDialogue(DialogueContext context);

    protected void moveTowardTile(int targetTileX, int targetTileY) {
        int targetWorldX = targetTileX * TILE_SIZE;
        int targetWorldY = targetTileY * TILE_SIZE;
        boolean moving = false;

        if (worldX < targetWorldX) {
            worldX += speed;
            direction = "right";
            moving = true;
        } else if (worldX > targetWorldX) {
            worldX -= speed;
            direction = "left";
            moving = true;
        }

        if (worldY < targetWorldY) {
            worldY += speed;
            direction = "down";
            moving = true;
        } else if (worldY > targetWorldY) {
            worldY -= speed;
            direction = "up";
            moving = true;
        }

        updateAnimation(moving);
        syncRenderPosition();
    }

    protected boolean isAtTile(int tileX, int tileY) {
        return getTileX() == tileX && getTileY() == tileY;
    }
}