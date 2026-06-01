package com.farmgame.ui;

import com.farmgame.inventory.Inventory;
import com.farmgame.inventory.InventorySlot;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public final class InventoryUi {
    public void draw(Graphics2D g2, Inventory inventory, int screenWidth, int screenHeight) {
        int slotSize = 48;
        int margin = 12;
        int startX = margin;
        int startY = screenHeight - slotSize - margin;

        g2.setColor(new Color(14, 17, 22, 205));
        g2.fillRoundRect(startX - 8, startY - 8, inventory.slotCount() * (slotSize + 6) + 16, slotSize + 16, 14, 14);

        g2.setFont(new Font("Monospaced", Font.PLAIN, 12));
        for (int index = 0; index < inventory.slotCount(); index++) {
            int x = startX + index * (slotSize + 6);
            boolean selected = index == inventory.selectedSlotIndex();

            g2.setColor(selected ? new Color(240, 190, 76) : new Color(72, 78, 88));
            g2.fillRoundRect(x, startY, slotSize, slotSize, 10, 10);
            g2.setColor(new Color(25, 28, 34));
            g2.drawRoundRect(x, startY, slotSize, slotSize, 10, 10);

            if (index < inventory.slots().size()) {
                InventorySlot slot = inventory.slots().get(index);
                g2.setColor(Color.WHITE);
                g2.drawString(String.valueOf(index + 1), x + 5, startY + 14);
                g2.drawString(slot.item().displayName(), x + 4, startY + 30);
                g2.drawString("x" + slot.quantity(), x + 4, startY + 42);
            } else {
                g2.setColor(new Color(180, 180, 180, 100));
                g2.drawString(String.valueOf(index + 1), x + 5, startY + 14);
            }
        }

        if (inventory.getSelectedItem() != null) {
            g2.setColor(new Color(14, 17, 22, 205));
            g2.fillRoundRect(screenWidth - 230, screenHeight - 104, 214, 92, 14, 14);
            g2.setColor(Color.WHITE);
            g2.drawString("Selected: " + inventory.getSelectedItem().displayName(), screenWidth - 214, screenHeight - 78);
            g2.drawString("Type: " + inventory.getSelectedItem().kind(), screenWidth - 214, screenHeight - 60);
            g2.drawString("Value: " + inventory.getSelectedItem().value(), screenWidth - 214, screenHeight - 42);
            g2.drawString("Qty: " + inventory.getSelectedQuantity(), screenWidth - 214, screenHeight - 24);
        }
    }
}