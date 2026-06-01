package com.farmgame.farm;

import com.farmgame.crops.CropType;

import java.io.Serializable;
import java.util.Objects;

public abstract class Item implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String displayName;
    private final ItemKind kind;
    private final int value;
    private final boolean stackable;
    private final int maxStackSize;

    protected Item(String id, String displayName, ItemKind kind, int value, boolean stackable, int maxStackSize) {
        this.id = id;
        this.displayName = displayName;
        this.kind = kind;
        this.value = Math.max(0, value);
        this.stackable = stackable;
        this.maxStackSize = Math.max(1, maxStackSize);
    }

    public static Item seed(CropType cropType) {
        return new SeedItem(cropType);
    }

    public static Item crop(CropType cropType) {
        return new CropItem(cropType);
    }

    public static Item tool(Tool tool) {
        return new ToolItem(tool);
    }

    public static Item material(String id, String displayName, int value) {
        return new MaterialItem(id, displayName, value);
    }

    public static Item consumable(String id, String displayName, int value) {
        return new ConsumableItem(id, displayName, value);
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public ItemKind kind() {
        return kind;
    }

    public int value() {
        return value;
    }

    public boolean stackable() {
        return stackable;
    }

    public int maxStackSize() {
        return maxStackSize;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Item item)) {
            return false;
        }
        return Objects.equals(id, item.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}