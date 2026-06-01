package com.farmgame.ui;

import com.farmgame.app.GameWindow;
import com.farmgame.inventory.Inventory;
import com.farmgame.npc.NpcManager;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public final class UIRenderer {
    private final InventoryUi inventoryUi;
    private final DialogueBox dialogueBox;

    public UIRenderer(InventoryUi inventoryUi, DialogueBox dialogueBox) {
        this.inventoryUi = inventoryUi;
        this.dialogueBox = dialogueBox;
    }

    public void drawHud(Graphics2D g2, HudState hudState, Inventory inventory, NpcManager npcManager) {
        g2.setColor(new Color(15, 18, 20, 200));
        g2.fillRoundRect(16, 16, 430, 150, 16, 16);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.BOLD, 16));
        g2.drawString("Phase 8 Polish", 30, 40);
        g2.setFont(new Font("Monospaced", Font.PLAIN, 14));
        g2.drawString(hudState.dayLabel() + "  " + hudState.timeLabel(), 30, 62);
        g2.drawString("Season: " + hudState.seasonLabel() + "  Weather: " + hudState.weatherLabel(), 30, 80);
        g2.drawString("Stamina: " + hudState.staminaLabel() + "  Coins: " + inventory.coins(), 30, 98);
        g2.drawString("Selected: " + hudState.itemLabel(), 30, 116);
        g2.drawString(hudState.messageLabel(), 30, 136);

        inventoryUi.draw(g2, inventory, GameWindow.GAME_WIDTH, GameWindow.GAME_HEIGHT);
        if (npcManager.hasActiveDialogue()) {
            dialogueBox.draw(g2, npcManager.dialogueSession(), GameWindow.GAME_WIDTH, GameWindow.GAME_HEIGHT);
        }
    }
}