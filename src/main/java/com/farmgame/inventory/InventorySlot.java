package com.farmgame.inventory;

import com.farmgame.farm.Item;

import java.io.Serializable;

public final class InventorySlot implements Serializable {
    private static final long serialVersionUID = 1L;

    private Item item;
    private int quantity;

    public InventorySlot(Item item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    public Item item() {
        return item;
    }

    public int quantity() {
        return quantity;
    }

    public boolean canStack(Item otherItem) {
        return item != null && item.equals(otherItem) && item.stackable() && quantity < item.maxStackSize();
    }

    public int add(int amount) {
        int space = item.maxStackSize() - quantity;
        int added = Math.min(space, amount);
        quantity += added;
        return amount - added;
    }

    public boolean remove(int amount) {
        if (amount <= 0 || amount > quantity) {
            return false;
        }
        quantity -= amount;
        if (quantity == 0) {
            item = null;
        }
        return true;
    }

    public boolean isEmpty() {
        return item == null || quantity <= 0;
    }

    public void clear() {
        item = null;
        quantity = 0;
    }

    public void restore(Item restoredItem, int restoredQuantity) {
        item = restoredItem;
        quantity = Math.max(0, restoredQuantity);
    }
}