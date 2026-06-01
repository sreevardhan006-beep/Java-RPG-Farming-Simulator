package com.farmgame.entities;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

public final class SpriteLoader {
    private SpriteLoader() {
    }

    public static BufferedImage loadSprite(String resourcePath, Color baseColor, Color accentColor, String direction, int frame) {
        try (InputStream inputStream = SpriteLoader.class.getResourceAsStream(resourcePath)) {
            if (inputStream != null) {
                BufferedImage image = ImageIO.read(inputStream);
                if (image != null) {
                    return image;
                }
            }
        } catch (IOException ignored) {
        }

        return createPlaceholder(baseColor, accentColor, direction, frame);
    }

    private static BufferedImage createPlaceholder(Color baseColor, Color accentColor, String direction, int frame) {
        BufferedImage image = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.setColor(new Color(0, 0, 0, 0));
            g2.fillRect(0, 0, 32, 32);

            g2.setColor(baseColor);
            g2.fillRect(8, 8, 16, 18);

            g2.setColor(accentColor);
            if ("player".equals(direction)) {
                g2.fillRect(11, 4 + (frame == 1 ? 0 : 1), 10, 5);
                g2.fillRect(12, 12, 4, 9);
                g2.fillRect(16, 12, 4, 9);
                g2.fillRect(6, 13, 4, 8);
                g2.fillRect(22, 13, 4, 8);
            } else {
                g2.fillRect(10, 6, 12, 4);
                g2.fillRect(12, 12, 8, 10);
            }

            g2.setStroke(new BasicStroke(1f));
            g2.drawRect(8, 8, 16, 18);

            if ("up".equals(direction)) {
                drawArrow(g2, 16, 3, 6, -1, accentColor);
            } else if ("down".equals(direction)) {
                drawArrow(g2, 16, 29, 6, 1, accentColor);
            } else if ("left".equals(direction)) {
                drawArrow(g2, 3, 16, -1, 6, accentColor);
            } else if ("right".equals(direction)) {
                drawArrow(g2, 29, 16, 1, 6, accentColor);
            }
        } finally {
            g2.dispose();
        }

        return image;
    }

    private static void drawArrow(Graphics2D g2, int x, int y, int deltaX, int deltaY, Color color) {
        Path2D path = new Path2D.Double();
        path.moveTo(x, y);
        path.lineTo(x + deltaX * 5, y + deltaY * 5);
        path.lineTo(x + deltaX * 2 - deltaY * 2, y + deltaY * 2 + deltaX * 2);
        path.closePath();
        g2.setColor(color);
        g2.fill(path);
    }
}