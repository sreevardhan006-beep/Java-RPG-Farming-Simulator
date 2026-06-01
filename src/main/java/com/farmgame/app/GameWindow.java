package com.farmgame.app;

import javax.swing.JFrame;

public final class GameWindow extends JFrame {
    public static final int GAME_WIDTH = 960;
    public static final int GAME_HEIGHT = 540;
    public static final int TILE_SIZE = 32;
    public static final int WORLD_COLUMNS = 50;
    public static final int WORLD_ROWS = 50;
    public static final int WORLD_WIDTH = WORLD_COLUMNS * TILE_SIZE;
    public static final int WORLD_HEIGHT = WORLD_ROWS * TILE_SIZE;

    private final GamePanel gamePanel;

    public GameWindow() {
        super("Java RPG Farming Prototype");
        gamePanel = new GamePanel();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setContentPane(gamePanel);
        pack();
        setLocationRelativeTo(null);
    }

    public void showWindow() {
        setVisible(true);
        gamePanel.requestFocusInWindow();
        gamePanel.startGameThread();
    }
}