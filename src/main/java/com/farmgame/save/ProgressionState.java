package com.farmgame.save;

import com.farmgame.crops.CropType;

import java.io.Serializable;
import java.util.EnumSet;
import java.util.Set;

public final class ProgressionState implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Set<CropType> unlockedCropTypes = EnumSet.noneOf(CropType.class);
    private final Set<Achievement> unlockedAchievements = EnumSet.noneOf(Achievement.class);
    private int farmExpansionLevel;

    public ProgressionState() {
        unlockedCropTypes.add(CropType.TURNIP);
        unlockedCropTypes.add(CropType.CARROT);
        unlockedCropTypes.add(CropType.POTATO);
        unlockedCropTypes.add(CropType.LETTUCE);
    }

    public boolean isCropUnlocked(CropType cropType) {
        return unlockedCropTypes.contains(cropType);
    }

    public void unlockCrop(CropType cropType) {
        unlockedCropTypes.add(cropType);
    }

    public Set<CropType> unlockedCropTypes() {
        return Set.copyOf(unlockedCropTypes);
    }

    public int farmExpansionLevel() {
        return farmExpansionLevel;
    }

    public void expandFarm() {
        farmExpansionLevel++;
    }

    public boolean hasAchievement(Achievement achievement) {
        return unlockedAchievements.contains(achievement);
    }

    public boolean unlockAchievement(Achievement achievement) {
        return unlockedAchievements.add(achievement);
    }

    public Set<Achievement> unlockedAchievements() {
        return Set.copyOf(unlockedAchievements);
    }

    public void restore(Set<CropType> unlockedCrops, int farmExpansionLevel) {
        unlockedCropTypes.clear();
        unlockedCropTypes.addAll(unlockedCrops);
        this.farmExpansionLevel = Math.max(0, farmExpansionLevel);
    }

    public void restore(Snapshot snapshot) {
        restore(snapshot.unlockedCropTypes(), snapshot.farmExpansionLevel());
        unlockedAchievements.clear();
        unlockedAchievements.addAll(snapshot.unlockedAchievements());
    }

    public Snapshot snapshot() {
        return new Snapshot(EnumSet.copyOf(unlockedCropTypes), EnumSet.copyOf(unlockedAchievements), farmExpansionLevel);
    }

    public record Snapshot(Set<CropType> unlockedCropTypes, Set<Achievement> unlockedAchievements, int farmExpansionLevel) implements Serializable {
        private static final long serialVersionUID = 1L;

        public Snapshot {
            unlockedCropTypes = unlockedCropTypes.isEmpty() ? EnumSet.noneOf(CropType.class) : EnumSet.copyOf(unlockedCropTypes);
            unlockedAchievements = unlockedAchievements.isEmpty() ? EnumSet.noneOf(Achievement.class) : EnumSet.copyOf(unlockedAchievements);
        }
    }

    public enum Achievement {
        FIRST_HARVEST,
        FIRST_SALE,
        FIRST_EXPANSION,
        FIVE_DAYS,
        ALL_CROPS_UNLOCKED
    }
}
