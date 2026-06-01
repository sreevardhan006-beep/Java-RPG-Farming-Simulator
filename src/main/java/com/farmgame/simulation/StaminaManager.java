package com.farmgame.simulation;

public final class StaminaManager {
    private final int maxStamina;
    private int currentStamina;

    public StaminaManager(int maxStamina) {
        this.maxStamina = Math.max(1, maxStamina);
        this.currentStamina = this.maxStamina;
    }

    public boolean canUse(int amount) {
        return currentStamina >= amount;
    }

    public boolean use(int amount) {
        if (!canUse(amount)) {
            return false;
        }
        currentStamina -= amount;
        return true;
    }

    public void recover(int amount) {
        currentStamina = Math.min(maxStamina, currentStamina + Math.max(0, amount));
    }

    public void restoreFull() {
        currentStamina = maxStamina;
    }

    public int currentStamina() {
        return currentStamina;
    }

    public int maxStamina() {
        return maxStamina;
    }
}