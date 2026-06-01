package com.farmgame.farm;

public final class ConsumableItem extends Item {
    public ConsumableItem(String id, String displayName, int value) {
        super(id, displayName, ItemKind.CONSUMABLE, value, true, 99);
    }
}