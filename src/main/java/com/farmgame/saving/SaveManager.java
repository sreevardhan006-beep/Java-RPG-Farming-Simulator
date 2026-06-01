package com.farmgame.saving;

public final class SaveManager {
    public SaveGame createSnapshot(int coins, int dayMinute) {
        return new SaveGame(coins, dayMinute);
    }
}