package com.farmgame.inventory;

import com.farmgame.farm.Item;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public final class Inventory implements Serializable {
    private static final long serialVersionUID = 1L;

    private static final int DEFAULT_MAX_SLOTS = 9;

    private final List<InventorySlot> slots = new ArrayList<>();
    private int coins;
    private int selectedSlotIndex;
    private int slotLimit = DEFAULT_MAX_SLOTS;

    public boolean addItem(Item item, int amount) {
        if (amount <= 0) {
            return false;
        }

        int remaining = amount;
        if (item.stackable()) {
            for (InventorySlot slot : slots) {
                if (slot.canStack(item)) {
                    remaining = slot.add(remaining);
                    if (remaining == 0) {
                        return true;
                    }
                }
            }
        }

        while (remaining > 0 && slots.size() < slotLimit) {
            int quantity = item.stackable() ? Math.min(item.maxStackSize(), remaining) : 1;
            slots.add(new InventorySlot(item, quantity));
            remaining -= quantity;
        }

        return remaining == 0;
    }

    public boolean hasItem(Item item, int amount) {
        return getCount(item) >= amount;
    }

    public boolean removeItem(Item item, int amount) {
        if (!hasItem(item, amount)) {
            return false;
        }

        int remaining = amount;
        for (InventorySlot slot : slots) {
            if (remaining == 0) {
                break;
            }
            if (slot.item() != null && slot.item().equals(item)) {
                int toRemove = Math.min(slot.quantity(), remaining);
                if (slot.remove(toRemove)) {
                    remaining -= toRemove;
                }
            }
        }

        slots.removeIf(InventorySlot::isEmpty);
        if (selectedSlotIndex >= slots.size()) {
            selectedSlotIndex = Math.max(0, slots.size() - 1);
        }
        return true;
    }

    public int getCount(Item item) {
        int total = 0;
        for (InventorySlot slot : slots) {
            if (slot.item() != null && slot.item().equals(item)) {
                total += slot.quantity();
            }
        }
        return total;
    }

    public String getCountLabel(Item item) {
        return item == null ? "0" : String.valueOf(getCount(item));
    }

    public List<InventorySlot> slots() {
        return List.copyOf(slots);
    }

    public int slotCount() {
        return slotLimit;
    }

    public int selectedSlotIndex() {
        return selectedSlotIndex;
    }

    public void selectSlot(int index) {
        if (index < 0) {
            return;
        }
        selectedSlotIndex = Math.min(index, Math.max(0, slotLimit - 1));
    }

    public Item getSelectedItem() {
        if (selectedSlotIndex < 0 || selectedSlotIndex >= slots.size()) {
            return null;
        }
        return slots.get(selectedSlotIndex).item();
    }

    public int getSelectedQuantity() {
        if (selectedSlotIndex < 0 || selectedSlotIndex >= slots.size()) {
            return 0;
        }
        return slots.get(selectedSlotIndex).quantity();
    }

    public boolean canAfford(int amount) {
        return coins >= amount;
    }

    public boolean spendCoins(int amount) {
        if (!canAfford(amount)) {
            return false;
        }
        coins -= amount;
        return true;
    }

    public void earnCoins(int amount) {
        coins = Math.max(0, coins + amount);
    }

    public void addCoins(int amount) {
        earnCoins(amount);
    }

    public int coins() {
        return coins;
    }

    public int maxSlots() {
        return slotLimit;
    }

    public boolean upgradeCapacity(int extraSlots) {
        if (extraSlots <= 0) {
            return false;
        }

        slotLimit += extraSlots;
        return true;
    }

    public List<InventorySlot> items() {
        return List.copyOf(slots);
    }

    public void restoreFrom(Inventory snapshot) {
        slots.clear();
        for (InventorySlot slot : snapshot.slots) {
            InventorySlot restoredSlot = new InventorySlot(null, 0);
            restoredSlot.restore(slot.item(), slot.quantity());
            slots.add(restoredSlot);
        }
        coins = snapshot.coins;
        selectedSlotIndex = snapshot.selectedSlotIndex;
        slotLimit = snapshot.slotLimit;
    }
}