package com.farmgame.economy;

import com.farmgame.crops.CropType;
import com.farmgame.farm.CropItem;
import com.farmgame.farm.Item;
import com.farmgame.farm.Tool;
import com.farmgame.inventory.InventorySlot;
import com.farmgame.inventory.Inventory;

public final class ShopSystem {
    public int sellCropStack(Inventory inventory, CropItem cropItem) {
        if (cropItem == null) {
            return 0;
        }

        int amount = inventory.getCount(cropItem);
        if (amount <= 0 || !inventory.removeItem(cropItem, amount)) {
            return 0;
        }

        int payout = cropItem.value() * amount;
        inventory.earnCoins(payout);
        return payout;
    }

    public boolean buyItem(Inventory inventory, Item item, int amount) {
        int cost = item.value() * amount;
        if (amount <= 0 || !inventory.canAfford(cost)) {
            return false;
        }

        if (!inventory.addItem(item, amount)) {
            return false;
        }

        inventory.spendCoins(cost);
        return true;
    }

    public boolean buySeeds(Inventory inventory, CropType cropType, int amount) {
        return buyItem(inventory, Item.seed(cropType), amount);
    }

    public boolean buyTool(Inventory inventory, Tool tool) {
        return buyItem(inventory, Item.tool(tool), 1);
    }

    public int sellAllCrops(Inventory inventory) {
        int totalEarned = 0;
        for (InventorySlot slot : inventory.slots()) {
            if (slot.item() instanceof CropItem cropItem) {
                int quantity = slot.quantity();
                if (quantity > 0 && inventory.removeItem(cropItem, quantity)) {
                    int payout = cropItem.value() * quantity;
                    inventory.earnCoins(payout);
                    totalEarned += payout;
                }
            }
        }
        return totalEarned;
    }

    public boolean purchaseUpgrade(Inventory inventory, int cost, int extraSlots) {
        if (cost <= 0 || extraSlots <= 0 || !inventory.canAfford(cost)) {
            return false;
        }

        if (!inventory.spendCoins(cost)) {
            return false;
        }

        return inventory.upgradeCapacity(extraSlots);
    }
}