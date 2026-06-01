package com.farmgame.ui;

import com.farmgame.npc.DialogueSession;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

public final class DialogueBox {
    public void draw(Graphics2D g2, DialogueSession session, int screenWidth, int screenHeight) {
        if (session == null || session.node() == null) {
            return;
        }

        int boxX = 24;
        int boxY = screenHeight - 182;
        int boxWidth = screenWidth - 48;
        int boxHeight = 158;

        g2.setColor(new Color(10, 12, 16, 230));
        g2.fillRoundRect(boxX, boxY, boxWidth, boxHeight, 18, 18);
        g2.setColor(new Color(242, 220, 161));
        g2.drawRoundRect(boxX, boxY, boxWidth, boxHeight, 18, 18);

        g2.setFont(new Font("Monospaced", Font.BOLD, 14));
        g2.drawString(session.npc().name(), boxX + 18, boxY + 24);

        g2.setFont(new Font("Monospaced", Font.PLAIN, 14));
        FontMetrics metrics = g2.getFontMetrics();
        List<String> visibleLines = session.visibleLines();
        List<String> wrappedLines = new ArrayList<>();
        for (String line : visibleLines) {
            wrappedLines.addAll(wrapLine(line, metrics, boxWidth - 36));
        }

        int textY = boxY + 50;
        int maxLines = Math.min(4, wrappedLines.size());
        for (int i = 0; i < maxLines; i++) {
            g2.drawString(wrappedLines.get(i), boxX + 18, textY + (i * 20));
        }

        if (!session.node().options().isEmpty() && session.hasOptions()) {
            int optionY = boxY + 102;
            for (int index = 0; index < session.node().options().size(); index++) {
                String label = (index + 1) + ". " + session.node().options().get(index).label();
                g2.drawString(label, boxX + 18, optionY + (index * 18));
            }
        } else {
            g2.drawString("E to continue", boxX + boxWidth - 124, boxY + boxHeight - 16);
        }
    }

    private List<String> wrapLine(String text, FontMetrics metrics, int maxWidth) {
        List<String> lines = new ArrayList<>();
        StringBuilder currentLine = new StringBuilder();
        for (String word : text.split(" ")) {
            String candidate = currentLine.length() == 0 ? word : currentLine + " " + word;
            if (metrics.stringWidth(candidate) > maxWidth && currentLine.length() > 0) {
                lines.add(currentLine.toString());
                currentLine.setLength(0);
                currentLine.append(word);
            } else {
                if (currentLine.length() > 0) {
                    currentLine.append(' ');
                }
                currentLine.append(word);
            }
        }
        if (currentLine.length() > 0) {
            lines.add(currentLine.toString());
        }
        return lines;
    }
}