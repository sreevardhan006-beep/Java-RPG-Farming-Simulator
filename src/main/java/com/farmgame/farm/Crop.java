package com.farmgame.farm;

import com.farmgame.crops.CropStage;
import com.farmgame.crops.CropType;
import com.farmgame.simulation.Season;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.util.EnumMap;
import java.util.Map;

public final class Crop {
    private final CropType cropType;
    private final int daysRequiredToMature;
    private double growthProgress;
    private boolean watered;
    private boolean planted;
    private boolean readyToHarvest;
    private final Map<CropStage, BufferedImage> sprites;

    public Crop(CropType cropType) {
        this(cropType, cropType.daysRequiredToMature());
    }

    public Crop(CropType cropType, int daysRequiredToMature) {
        this.cropType = cropType;
        this.daysRequiredToMature = daysRequiredToMature;
        this.sprites = new EnumMap<>(CropStage.class);
        for (CropStage stage : CropStage.values()) {
            sprites.put(stage, loadSprite(stage));
        }
    }

    public CropType cropType() {
        return cropType;
    }

    public int daysRequiredToMature() {
        return daysRequiredToMature;
    }

    public int growthDays() {
        return (int) Math.floor(growthProgress);
    }

    public boolean watered() {
        return watered;
    }

    public boolean planted() {
        return planted;
    }

    public boolean readyToHarvest() {
        return readyToHarvest;
    }

    public void plant() {
        planted = true;
        watered = false;
        readyToHarvest = false;
        growthProgress = 0;
    }

    public void water() {
        watered = true;
    }

    public void clearWatered() {
        watered = false;
    }

    public void advanceDay(Season season) {
        if (!planted || readyToHarvest) {
            watered = false;
            return;
        }

        if (watered) {
            growthProgress += season.growthMultiplier();
            if (growthProgress >= daysRequiredToMature) {
                readyToHarvest = true;
            }
        }

        watered = false;
    }

    public void harvest() {
        planted = false;
        watered = false;
        readyToHarvest = false;
        growthProgress = 0;
    }

    public CropStage stage() {
        if (readyToHarvest) {
            return CropStage.MATURE;
        }
        if (!planted || growthProgress <= 0) {
            return CropStage.SEED;
        }
        double progressRatio = growthProgress / daysRequiredToMature;
        if (progressRatio < 0.25) {
            return CropStage.SEEDLING;
        }
        if (progressRatio < 0.5) {
            return CropStage.SPROUT;
        }
        if (progressRatio < 0.75) {
            return CropStage.LEAFY;
        }
        if (progressRatio < 1.0) {
            return CropStage.BLOOM;
        }
        return CropStage.MATURE;
    }

    public CropStage visualStage() {
        return stage();
    }

    public BufferedImage sprite(CropStage stage) {
        return sprites.get(stage);
    }

    public State snapshot() {
        return new State(cropType, daysRequiredToMature, growthProgress, watered, planted, readyToHarvest);
    }

    public static Crop fromState(State state) {
        Crop crop = new Crop(state.cropType(), state.daysRequiredToMature());
        crop.growthProgress = state.growthProgress();
        crop.watered = state.watered();
        crop.planted = state.planted();
        crop.readyToHarvest = state.readyToHarvest();
        return crop;
    }

    private BufferedImage loadSprite(CropStage stage) {
        String resourcePath = "/assets/crops/" + cropType.name().toLowerCase() + "/" + stage.name().toLowerCase() + ".png";
        try (InputStream inputStream = Crop.class.getResourceAsStream(resourcePath)) {
            if (inputStream != null) {
                BufferedImage image = ImageIO.read(inputStream);
                if (image != null) {
                    return image;
                }
            }
        } catch (IOException ignored) {
        }

        BufferedImage image = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.setColor(new Color(0, 0, 0, 0));
            g2.fillRect(0, 0, 32, 32);
            switch (stage) {
                case SEED -> {
                    g2.setColor(cropType.stemColor());
                    g2.fillRect(14, 15, 4, 4);
                    g2.setColor(cropType.bloomColor());
                    g2.fillOval(13, 13, 6, 6);
                }
                case SEEDLING -> {
                    g2.setColor(cropType.stemColor());
                    g2.fillRect(14, 11, 4, 10);
                    g2.setColor(cropType.bloomColor());
                    g2.fillOval(10, 10, 12, 12);
                }
                case SPROUT -> {
                    g2.setColor(cropType.stemColor());
                    g2.fillRect(14, 8, 4, 14);
                    g2.fillOval(8, 10, 16, 12);
                    g2.fillOval(11, 6, 10, 8);
                }
                case LEAFY -> {
                    g2.setColor(cropType.stemColor());
                    g2.fillRect(13, 6, 6, 16);
                    g2.fillOval(6, 8, 20, 12);
                    g2.fillOval(8, 14, 16, 10);
                }
                case BLOOM, MATURE -> {
                    g2.setColor(cropType.stemColor());
                    g2.fillRect(12, 5, 8, 18);
                    g2.setColor(cropType.bloomColor());
                    g2.fillOval(7, 6, 18, 14);
                    g2.fillOval(10, 12, 12, 12);
                    if (stage == CropStage.MATURE) {
                        g2.setColor(new Color(248, 216, 92));
                        g2.fillOval(12, 10, 8, 8);
                    }
                }
            }
        } finally {
            g2.dispose();
        }
        return image;
    }

    public record State(CropType cropType, int daysRequiredToMature, double growthProgress, boolean watered, boolean planted, boolean readyToHarvest) implements Serializable {
        private static final long serialVersionUID = 1L;
    }
}