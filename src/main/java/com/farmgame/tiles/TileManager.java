package com.farmgame.tiles;

import com.farmgame.app.GameWindow;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public final class TileManager {
    private static final int TILE_SIZE = GameWindow.TILE_SIZE;

    private final Tile[] tiles = new Tile[16];
    private final int[][] mapTileNum;
    private final int worldColumns;
    private final int worldRows;

    public TileManager() {
        loadTileImages();
        int[][] loadedMap = loadMap("/maps/world01.txt");
        worldRows = loadedMap.length;
        worldColumns = loadedMap[0].length;
        mapTileNum = loadedMap;
    }

    public int getWorldColumns() {
        return worldColumns;
    }

    public int getWorldRows() {
        return worldRows;
    }

    public int getWorldWidth() {
        return worldColumns * TILE_SIZE;
    }

    public int getWorldHeight() {
        return worldRows * TILE_SIZE;
    }

    public void draw(Graphics2D g2, int cameraX, int cameraY) {
        int firstColumn = Math.max(0, cameraX / TILE_SIZE);
        int lastColumn = Math.min(worldColumns - 1, (cameraX + GameWindow.GAME_WIDTH) / TILE_SIZE + 1);
        int firstRow = Math.max(0, cameraY / TILE_SIZE);
        int lastRow = Math.min(worldRows - 1, (cameraY + GameWindow.GAME_HEIGHT) / TILE_SIZE + 1);

        for (int row = firstRow; row <= lastRow; row++) {
            for (int column = firstColumn; column <= lastColumn; column++) {
                int tileNum = mapTileNum[row][column];
                Tile tile = tiles[tileNum];
                if (tile == null || tile.image() == null) {
                    continue;
                }

                int screenX = column * TILE_SIZE - cameraX;
                int screenY = row * TILE_SIZE - cameraY;
                g2.drawImage(tile.image(), screenX, screenY, TILE_SIZE, TILE_SIZE, null);
            }
        }
    }

    public boolean isCollisionAt(int worldX, int worldY, int width, int height) {
        int leftColumn = Math.max(0, worldX / TILE_SIZE);
        int rightColumn = Math.min(worldColumns - 1, (worldX + width - 1) / TILE_SIZE);
        int topRow = Math.max(0, worldY / TILE_SIZE);
        int bottomRow = Math.min(worldRows - 1, (worldY + height - 1) / TILE_SIZE);

        for (int row = topRow; row <= bottomRow; row++) {
            for (int column = leftColumn; column <= rightColumn; column++) {
                int tileNum = mapTileNum[row][column];
                Tile tile = tiles[tileNum];
                if (tile != null && tile.collision()) {
                    return true;
                }
            }
        }

        return false;
    }

    private void loadTileImages() {
        tiles[0] = createTile("/tilesets/grass.png", false, new Color(92, 140, 74), new Color(70, 110, 56));
        tiles[1] = createTile("/tilesets/dirt.png", false, new Color(118, 84, 52), new Color(92, 62, 36));
        tiles[2] = createTile("/tilesets/water.png", true, new Color(62, 112, 168), new Color(36, 73, 132));
        tiles[3] = createTile("/tilesets/tree.png", true, new Color(71, 122, 58), new Color(92, 66, 39));
        tiles[4] = createTile("/tilesets/fence.png", true, new Color(168, 132, 76), new Color(114, 88, 49));
        tiles[5] = createTile("/tilesets/path.png", false, new Color(186, 162, 116), new Color(146, 121, 82));
        tiles[6] = createTile("/tilesets/rock.png", true, new Color(140, 148, 156), new Color(90, 98, 108));
    }

    private Tile createTile(String resourcePath, boolean collision, Color baseColor, Color accentColor) {
        Tile tile = new Tile();
        tile.setCollision(collision);
        tile.setImage(loadImage(resourcePath, baseColor, accentColor));
        return tile;
    }

    private BufferedImage loadImage(String resourcePath, Color baseColor, Color accentColor) {
        try (InputStream inputStream = TileManager.class.getResourceAsStream(resourcePath)) {
            if (inputStream != null) {
                BufferedImage image = ImageIO.read(inputStream);
                if (image != null) {
                    return image;
                }
            }
        } catch (IOException ignored) {
        }

        BufferedImage image = new BufferedImage(TILE_SIZE, TILE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        try {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            g2.setColor(baseColor);
            g2.fillRect(0, 0, TILE_SIZE, TILE_SIZE);
            g2.setColor(accentColor);
            g2.drawRect(0, 0, TILE_SIZE - 1, TILE_SIZE - 1);
            g2.drawLine(0, TILE_SIZE / 2, TILE_SIZE - 1, TILE_SIZE / 2);
            g2.drawLine(TILE_SIZE / 2, 0, TILE_SIZE / 2, TILE_SIZE - 1);
        } finally {
            g2.dispose();
        }
        return image;
    }

    private int[][] loadMap(String resourcePath) {
        try (InputStream inputStream = TileManager.class.getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new IllegalStateException("Missing map resource: " + resourcePath);
            }

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                return reader.lines()
                    .filter(line -> !line.isBlank() && !line.startsWith("#"))
                    .map(line -> line.trim().split("\\s+"))
                    .map(tokens -> {
                        int[] row = new int[tokens.length];
                        for (int index = 0; index < tokens.length; index++) {
                            row[index] = Integer.parseInt(tokens[index]);
                        }
                        return row;
                    })
                    .toArray(int[][]::new);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load map resource: " + resourcePath, exception);
        }
    }
}