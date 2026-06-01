package com.farmgame;

import com.farmgame.app.GameWindow;

import javax.swing.SwingUtilities;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameWindow window = new GameWindow();
            window.showWindow();
        });
    }
}