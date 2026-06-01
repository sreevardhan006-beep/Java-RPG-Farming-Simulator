package com.farmgame.farm;

import com.farmgame.crops.CropType;

public final class CropItem extends Item {
    private final CropType cropType;

    public CropItem(CropType cropType) {
        super(cropType.name().toLowerCase() + "_crop", cropType.displayName(), ItemKind.CROP, cropType.sellPrice(), true, 99);
        this.cropType = cropType;
    }

    public CropType cropType() {
        return cropType;
    }
}