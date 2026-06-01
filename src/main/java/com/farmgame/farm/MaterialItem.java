package com.farmgame.farm;

public final class MaterialItem extends Item {
    public MaterialItem(String id, String displayName, int value) {
        super(id, displayName, ItemKind.MATERIAL, value, true, 99);
    }
}