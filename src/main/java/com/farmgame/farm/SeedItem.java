package com.farmgame.farm;

import com.farmgame.crops.CropType;

public final class SeedItem extends Item {
    private final CropType cropType;

    public SeedItem(CropType cropType) {
        super(cropType.name().toLowerCase() + "_seed", cropType.displayName() + " Seed", ItemKind.SEED, cropType.seedPrice(), true, 99);
        this.cropType = cropType;
    }

    public CropType cropType() {
        return cropType;
    }
}