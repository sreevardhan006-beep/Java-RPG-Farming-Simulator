package com.farmgame.crops;

public enum CropStage {
    SEED,
    SEEDLING,
    SPROUT,
    LEAFY,
    BLOOM,
    MATURE;

    public CropStage next() {
        return switch (this) {
            case SEED -> SEEDLING;
            case SEEDLING -> SPROUT;
            case SPROUT -> LEAFY;
            case LEAFY -> BLOOM;
            case BLOOM -> MATURE;
            case MATURE -> MATURE;
        };
    }
}