package com.farmgame.farm;

import com.farmgame.app.GameWindow;
import com.farmgame.entities.Player;
import com.farmgame.inventory.Inventory;
import com.farmgame.simulation.Season;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public final class FarmManager {
    private static final int TILE_SIZE = GameWindow.TILE_SIZE;

    private final FarmTile[][] farmTiles;
    private final int startColumn;
    private final int startRow;
    private int width;
    private int height;
    private final BufferedImage grassOverlay;
    private final BufferedImage tilledOverlay;
    private final BufferedImage wateredOverlay;
    private final BufferedImage plantedOverlay;
    private final BufferedImage readyOverlay;

    public FarmManager(int worldColumns, int worldRows) {
        startColumn = 14;
        startRow = 14;
        width = 8;
        height = 7;
        farmTiles = new FarmTile[worldRows][worldColumns];

        for (int row = startRow; row < startRow + height; row++) {
            for (int column = startColumn; column < startColumn + width; column++) {
                farmTiles[row][column] = new FarmTile();
            }
        }

        grassOverlay = createTileOverlay(new Color(0, 0, 0, 0), new Color(0, 0, 0, 0), null);
        tilledOverlay = createTileOverlay(new Color(118, 84, 52), new Color(92, 62, 36), "tilled");
        wateredOverlay = createTileOverlay(new Color(82, 104, 138), new Color(58, 80, 118), "watered");
        plantedOverlay = createTileOverlay(new Color(96, 84, 52), new Color(70, 110, 56), "planted");
        readyOverlay = createTileOverlay(new Color(96, 84, 52), new Color(240, 190, 76), "ready");
    }

    public void applyRain() {
        for (int row = startRow; row < startRow + height; row++) {
            for (int column = startColumn; column < startColumn + width; column++) {
                FarmTile farmTile = farmTiles[row][column];
                if (farmTile != null) {
                    farmTile.water();
                }
            }
        }
    }

    public void advanceDay(Season season) {
        for (int row = startRow; row < startRow + height; row++) {
            for (int column = startColumn; column < startColumn + width; column++) {
                FarmTile farmTile = farmTiles[row][column];
                if (farmTile != null) {
                    farmTile.advanceDay(season);
                }
            }
        }
    }

    public boolean expandArea(int extraWidth, int extraHeight) {
        if (extraWidth < 0 || extraHeight < 0) {
            return false;
        }

        int newWidth = Math.min(farmTiles[0].length - startColumn, width + extraWidth);
        int newHeight = Math.min(farmTiles.length - startRow, height + extraHeight);
        if (newWidth == width && newHeight == height) {
            return false;
        }

        for (int row = startRow; row < startRow + newHeight; row++) {
            for (int column = startColumn; column < startColumn + newWidth; column++) {
                if (farmTiles[row][column] == null) {
                    farmTiles[row][column] = new FarmTile();
                }
            }
        }

        width = newWidth;
        height = newHeight;
        return true;
    }

    public boolean useTool(Player player, ToolItem toolItem, Inventory inventory) {
        int targetColumn = player.getInteractionTileX();
        int targetRow = player.getInteractionTileY();
        FarmTile farmTile = getFarmTile(targetColumn, targetRow);
        if (farmTile == null) {
            return false;
        }

        return switch (toolItem.tool()) {
            case HAND -> harvest(farmTile, inventory);
            case HOE -> till(farmTile);
            case WATERING_CAN -> water(farmTile);
        };
    }

    public boolean plantSeed(Player player, SeedItem selectedItem, Inventory inventory) {
        int targetColumn = player.getInteractionTileX();
        int targetRow = player.getInteractionTileY();
        FarmTile farmTile = getFarmTile(targetColumn, targetRow);
        if (farmTile == null) {
            return false;
        }
        return plantSeed(farmTile, selectedItem, inventory);
    }

    public void draw(Graphics2D g2, int cameraX, int cameraY) {
        for (int row = startRow; row < startRow + height; row++) {
            for (int column = startColumn; column < startColumn + width; column++) {
                FarmTile farmTile = farmTiles[row][column];
                if (farmTile == null) {
                    continue;
                }

                int screenX = column * TILE_SIZE - cameraX;
                int screenY = row * TILE_SIZE - cameraY;
                drawTile(g2, farmTile, screenX, screenY);
            }
        }
    }

    private boolean till(FarmTile farmTile) {
        if (!farmTile.canTill()) {
            return false;
        }
        farmTile.till();
        return true;
    }

    private boolean water(FarmTile farmTile) {
        if (!farmTile.canWater()) {
            return false;
        }
        farmTile.water();
        return true;
    }

    private boolean plantSeed(FarmTile farmTile, SeedItem selectedItem, Inventory inventory) {
        if (selectedItem == null || !farmTile.canPlant()) {
            return false;
        }
        if (!inventory.removeItem(selectedItem, 1)) {
            return false;
        }

        farmTile.plant(new Crop(selectedItem.cropType()));
        return true;
    }

    private boolean harvest(FarmTile farmTile, Inventory inventory) {
        if (!farmTile.canHarvest()) {
            return false;
        }

        FarmTile.State snapshot = farmTile.snapshot();
        Crop harvestedCrop = farmTile.harvest();
        if (harvestedCrop == null) {
            return false;
        }

        if (!inventory.addItem(Item.crop(harvestedCrop.cropType()), 1)) {
            farmTile.restore(snapshot);
            return false;
        }

        return true;
    }

    private FarmTile getFarmTile(int column, int row) {
        if (row < 0 || row >= farmTiles.length || column < 0 || column >= farmTiles[row].length) {
            return null;
        }
        return farmTiles[row][column];
    }

    private void drawTile(Graphics2D g2, FarmTile farmTile, int x, int y) {
        BufferedImage overlay = grassOverlay;
        if (farmTile.state() == FarmTileState.TILLED) {
            overlay = tilledOverlay;
        } else if (farmTile.state() == FarmTileState.WATERED) {
            overlay = wateredOverlay;
        } else if (farmTile.state() == FarmTileState.PLANTED) {
            overlay = plantedOverlay;
        } else if (farmTile.state() == FarmTileState.READY) {
            overlay = readyOverlay;
        }

        g2.drawImage(overlay, x, y, TILE_SIZE, TILE_SIZE, null);

        if (farmTile.crop() != null) {
            drawCrop(g2, farmTile, x, y);
        }
    }

    private void drawCrop(Graphics2D g2, FarmTile farmTile, int x, int y) {
        Crop crop = farmTile.crop();
        if (crop == null) {
            return;
        }

        BufferedImage image = crop.sprite(crop.visualStage());
        if (image == null) {
            return;
        }

        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.drawImage(image, x, y, TILE_SIZE, TILE_SIZE, null);
        if (crop.watered()) {
            g2.setColor(new Color(72, 116, 196, 80));
            g2.fillRect(x, y, TILE_SIZE, TILE_SIZE);
        }
        if (farmTile.state() == FarmTileState.READY) {
            g2.setColor(new Color(246, 201, 84, 90));
            g2.fillRect(x, y, TILE_SIZE, TILE_SIZE);
        }
    }

    private BufferedImage createTileOverlay(Color baseColor, Color accentColor, String label) {
        BufferedImage image = new BufferedImage(TILE_SIZE, TILE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        try {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            g2.setColor(baseColor);
            g2.fillRect(0, 0, TILE_SIZE, TILE_SIZE);
            if (accentColor.getAlpha() > 0) {
                g2.setColor(accentColor);
                g2.drawRect(0, 0, TILE_SIZE - 1, TILE_SIZE - 1);
                g2.drawLine(0, TILE_SIZE / 2, TILE_SIZE - 1, TILE_SIZE / 2);
                g2.drawLine(TILE_SIZE / 2, 0, TILE_SIZE / 2, TILE_SIZE - 1);
            }
            if ("ready".equals(label)) {
                g2.setColor(new Color(246, 201, 84));
                g2.fillOval(11, 8, 10, 10);
                g2.fillOval(8, 14, 16, 10);
            } else if ("planted".equals(label)) {
                g2.setColor(new Color(66, 135, 76));
                g2.fillRect(14, 8, 4, 12);
                g2.fillOval(10, 12, 12, 8);
            } else if ("tilled".equals(label)) {
                g2.setColor(new Color(92, 62, 36));
                for (int row = 0; row < 4; row++) {
                    g2.fillRect(0, row * 8, TILE_SIZE, 3);
                }
            } else if ("watered".equals(label)) {
                g2.setColor(new Color(68, 112, 190, 130));
                g2.fillRect(0, 0, TILE_SIZE, TILE_SIZE);
            }
        } finally {
            g2.dispose();
        }
        return image;
    }

    public State snapshot() {
        List<FarmTile.State> tiles = new ArrayList<>();
        for (int row = startRow; row < startRow + height; row++) {
            for (int column = startColumn; column < startColumn + width; column++) {
                FarmTile farmTile = farmTiles[row][column];
                tiles.add(farmTile == null ? null : farmTile.snapshot());
            }
        }
        return new State(width, height, tiles);
    }

    public void restore(State state) {
        width = Math.max(1, Math.min(state.width(), farmTiles[0].length - startColumn));
        height = Math.max(1, Math.min(state.height(), farmTiles.length - startRow));

        int index = 0;
        for (int row = startRow; row < startRow + height; row++) {
            for (int column = startColumn; column < startColumn + width; column++) {
                FarmTile farmTile = farmTiles[row][column];
                if (farmTile == null) {
                    farmTile = new FarmTile();
                    farmTiles[row][column] = farmTile;
                }

                FarmTile.State tileState = index < state.tiles().size() ? state.tiles().get(index) : null;
                if (tileState != null) {
                    farmTile.restore(tileState);
                }
                index++;
            }
        }
    }

    public record State(int width, int height, List<FarmTile.State> tiles) implements Serializable {
        private static final long serialVersionUID = 1L;

        public State {
            tiles = List.copyOf(tiles);
        }
    }
}