package com.farmgame.farm;

import com.farmgame.simulation.Season;

import java.io.Serializable;

public final class FarmTile {
    private FarmTileState state = FarmTileState.GROUND;
    private Crop crop;

    public FarmTileState state() {
        return state;
    }

    public Crop crop() {
        return crop;
    }

    public boolean canTill() {
        return state == FarmTileState.GROUND;
    }

    public boolean canWater() {
        return state == FarmTileState.TILLED || state == FarmTileState.PLANTED;
    }

    public boolean canPlant() {
        return state == FarmTileState.TILLED || state == FarmTileState.WATERED;
    }

    public boolean canHarvest() {
        return state == FarmTileState.READY && crop != null && crop.readyToHarvest();
    }

    public void till() {
        if (canTill()) {
            state = FarmTileState.TILLED;
        }
    }

    public void water() {
        if (state == FarmTileState.TILLED) {
            state = FarmTileState.WATERED;
        } else if (state == FarmTileState.PLANTED && crop != null) {
            crop.water();
            state = FarmTileState.WATERED;
        }
    }

    public void plant(Crop newCrop) {
        if (!canPlant()) {
            return;
        }
        crop = newCrop;
        crop.plant();
        state = FarmTileState.PLANTED;
    }

    public void advanceDay(Season season) {
        if (crop == null) {
            if (state == FarmTileState.WATERED) {
                state = FarmTileState.TILLED;
            }
            return;
        }

        crop.advanceDay(season);
        if (crop.readyToHarvest()) {
            state = FarmTileState.READY;
        } else if (crop.planted()) {
            state = FarmTileState.PLANTED;
        }
    }

    public Crop harvest() {
        if (!canHarvest()) {
            return null;
        }

        Crop harvestedCrop = crop;
        crop.harvest();
        crop = null;
        state = FarmTileState.TILLED;
        return harvestedCrop;
    }

    public State snapshot() {
        return new State(state, crop == null ? null : crop.snapshot());
    }

    public void restore(State snapshot) {
        state = snapshot.state();
        crop = snapshot.cropState() == null ? null : Crop.fromState(snapshot.cropState());
    }

    public record State(FarmTileState state, Crop.State cropState) implements Serializable {
        private static final long serialVersionUID = 1L;
    }
}