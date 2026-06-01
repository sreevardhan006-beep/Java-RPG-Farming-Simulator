package com.farmgame.app;

import com.farmgame.crops.CropType;
import com.farmgame.audio.AudioManager;
import com.farmgame.economy.ShopSystem;
import com.farmgame.farm.FarmManager;
import com.farmgame.farm.Item;
import com.farmgame.farm.SeedItem;
import com.farmgame.farm.Tool;
import com.farmgame.farm.ToolItem;
import com.farmgame.entities.Npc;
import com.farmgame.entities.ShopkeeperNpc;
import com.farmgame.entities.VillagerNpc;
import com.farmgame.entities.Player;
import com.farmgame.effects.EffectsManager;
import com.farmgame.inventory.Inventory;
import com.farmgame.input.KeyHandler;
import com.farmgame.npc.NpcManager;
import com.farmgame.save.GameSaveData;
import com.farmgame.save.ProgressionState;
import com.farmgame.save.SaveManager;
import com.farmgame.tiles.TileManager;
import com.farmgame.ui.HudState;
import com.farmgame.ui.DialogueBox;
import com.farmgame.ui.InventoryUi;
import com.farmgame.ui.UIRenderer;
import com.farmgame.simulation.SeasonManager;
import com.farmgame.simulation.StaminaManager;
import com.farmgame.simulation.TimeAdvanceResult;
import com.farmgame.simulation.TimeManager;
import com.farmgame.simulation.WeatherSystem;

import javax.swing.JPanel;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.nio.file.Path;
import java.util.Random;

public final class GamePanel extends JPanel implements Runnable {
    private static final int FPS = 60;

    private enum GameMode {
        TITLE,
        PLAYING,
        PAUSED,
        SETTINGS,
        CONTROLS
    }

    private static final String[] TITLE_OPTIONS = {"Continue", "Settings", "Exit"};
    private static final String[] PAUSE_OPTIONS = {"Resume", "Settings", "Main Menu", "Exit"};
    private static final String[] SETTINGS_OPTIONS = {"Music Volume", "Effects Volume", "Fullscreen", "Controls", "Back"};

    private final KeyHandler keyHandler;
    private final TileManager tileManager;
    private final FarmManager farmManager;
    private final TimeManager timeManager;
    private final SeasonManager seasonManager;
    private final WeatherSystem weatherSystem;
    private final StaminaManager staminaManager;
    private final ShopSystem shopSystem;
    private final SaveManager saveManager;
    private final AudioManager audioManager;
    private final EffectsManager effectsManager;
    private final NpcManager npcManager;
    private final UIRenderer uiRenderer;
    private final Random random;
    private Thread gameThread;
    private final Player player;
    private final Inventory inventory;
    private final ProgressionState progressionState;
    private final HudState hudState;

    private GameMode gameMode;
    private GameMode menuReturnMode;
    private int cameraX;
    private int cameraY;
    private int frameShakeX;
    private int frameShakeY;
    private int titleSelection;
    private int pauseSelection;
    private int settingsSelection;
    private boolean fullscreenEnabled;
    private String actionMessage;
    private boolean rainAmbienceStarted;

    public GamePanel() {
        setPreferredSize(new Dimension(GameWindow.GAME_WIDTH, GameWindow.GAME_HEIGHT));
        setBackground(new Color(27, 44, 28));
        setDoubleBuffered(true);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);

        keyHandler = new KeyHandler();
        tileManager = new TileManager();
        farmManager = new FarmManager(tileManager.getWorldColumns(), tileManager.getWorldRows());
        timeManager = new TimeManager();
        seasonManager = new SeasonManager();
        weatherSystem = new WeatherSystem();
        staminaManager = new StaminaManager(100);
        shopSystem = new ShopSystem();
        saveManager = new SaveManager(Path.of(System.getProperty("user.home"), ".java_rpg_saves"));
        audioManager = new AudioManager();
        effectsManager = new EffectsManager();
        npcManager = new NpcManager();
        uiRenderer = new UIRenderer(new InventoryUi(), new DialogueBox());
        random = new Random();
        player = new Player(18, 18);
        inventory = new Inventory();
        progressionState = new ProgressionState();
        hudState = new HudState();
        gameMode = GameMode.TITLE;
        menuReturnMode = GameMode.TITLE;
        titleSelection = 0;
        pauseSelection = 0;
        settingsSelection = 0;
        fullscreenEnabled = false;
        audioManager.setMusicVolume(7);
        audioManager.setEffectsVolume(7);
        inventory.addItem(Item.tool(Tool.HAND), 1);
        inventory.addItem(Item.tool(Tool.HOE), 1);
        inventory.addItem(Item.tool(Tool.WATERING_CAN), 1);
        inventory.addItem(Item.seed(CropType.TURNIP), 6);
        inventory.addItem(Item.seed(CropType.CARROT), 4);
        inventory.addItem(Item.seed(CropType.POTATO), 4);
        inventory.addItem(Item.seed(CropType.LETTUCE), 2);
        inventory.selectSlot(0);
        weatherSystem.rollForNextDay(seasonManager.currentSeason(), random);
        if (weatherSystem.isRaining()) {
            farmManager.applyRain();
        }
        actionMessage = "Press Enter to start";
        cameraX = 0;
        cameraY = 0;

        npcManager.addNpc(new ShopkeeperNpc(28, 20));
        npcManager.addNpc(new VillagerNpc(22, 17, "Ari", 2));
        npcManager.addNpc(new VillagerNpc(34, 24, "Bram", 3));

        audioManager.startBackgroundMusic();

        addKeyListener(keyHandler);
    }

    public void startGameThread() {
        if (gameThread != null) {
            return;
        }
        gameThread = new Thread(this, "game-thread");
        gameThread.start();
    }

    @Override
    public void run() {
        double drawInterval = 1_000_000_000.0 / FPS;
        double delta = 0;
        long lastTime = System.nanoTime();

        while (gameThread != null) {
            long currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            lastTime = currentTime;

            while (delta >= 1) {
                update();
                repaint();
                delta--;
            }

            Thread.yield();
        }
    }

    public void update() {
        effectsManager.update();

        switch (gameMode) {
            case TITLE -> updateTitleMode();
            case PLAYING -> updatePlayingMode();
            case PAUSED -> updatePauseMode();
            case SETTINGS -> updateSettingsMode();
            case CONTROLS -> updateControlsMode();
        }
    }

    private void updateTitleMode() {
        if (keyHandler.consumePausePressed() || keyHandler.consumeMenuBackPressed()) {
            return;
        }

        if (keyHandler.consumeMenuUpPressed()) {
            titleSelection = wrapSelection(titleSelection - 1, TITLE_OPTIONS.length);
        }
        if (keyHandler.consumeMenuDownPressed()) {
            titleSelection = wrapSelection(titleSelection + 1, TITLE_OPTIONS.length);
        }
        if (keyHandler.consumeMenuConfirmPressed()) {
            activateTitleSelection();
        }
    }

    private void updatePlayingMode() {
        if (keyHandler.consumePausePressed()) {
            gameMode = GameMode.PAUSED;
            pauseSelection = 0;
            actionMessage = "Paused";
            return;
        }

        boolean dialogueOpen = npcManager.hasActiveDialogue();

        if (keyHandler.consumeSleepPressed()) {
            completeDay(true);
            checkProgressionMilestones();
            updateCamera();
            updateHud();
            return;
        }

        if (!dialogueOpen) {
            boolean moved = player.update(keyHandler, tileManager);
            if (moved) {
                audioManager.playCue("step");
            }
            handleSlotSelection();
            handleSaveLoadShortcuts();
            handleInteraction();

            TimeAdvanceResult timeAdvance = timeManager.tickFrame();
            if (timeAdvance.hourAdvanced()) {
                staminaManager.recover(1);
            }
            if (timeAdvance.dayEndTriggered()) {
                completeDay(false);
            }
        } else {
            handleDialogueInput();
        }

        if (!dialogueOpen) {
            npcManager.update(timeManager);
        }
        if (weatherSystem.isRaining()) {
            farmManager.applyRain();
            if (!rainAmbienceStarted) {
                audioManager.startRainAmbience();
                rainAmbienceStarted = true;
            }
        } else {
            audioManager.stopRainAmbience();
            rainAmbienceStarted = false;
        }

        updateCamera();
        updateHud();
        checkProgressionMilestones();
    }

    private void updatePauseMode() {
        if (keyHandler.consumePausePressed() || keyHandler.consumeMenuBackPressed()) {
            gameMode = GameMode.PLAYING;
            actionMessage = "Resumed";
            return;
        }

        if (keyHandler.consumeMenuUpPressed()) {
            pauseSelection = wrapSelection(pauseSelection - 1, PAUSE_OPTIONS.length);
        }
        if (keyHandler.consumeMenuDownPressed()) {
            pauseSelection = wrapSelection(pauseSelection + 1, PAUSE_OPTIONS.length);
        }
        if (keyHandler.consumeMenuConfirmPressed()) {
            activatePauseSelection();
        }
    }

    private void updateSettingsMode() {
        if (keyHandler.consumeMenuBackPressed() || keyHandler.consumePausePressed()) {
            gameMode = menuReturnMode;
            return;
        }

        if (keyHandler.consumeMenuUpPressed()) {
            settingsSelection = wrapSelection(settingsSelection - 1, SETTINGS_OPTIONS.length);
        }
        if (keyHandler.consumeMenuDownPressed()) {
            settingsSelection = wrapSelection(settingsSelection + 1, SETTINGS_OPTIONS.length);
        }

        boolean changed = false;
        if (settingsSelection == 0) {
            if (keyHandler.consumeMenuLeftPressed()) {
                audioManager.setMusicVolume(audioManager.musicVolume() - 1);
                changed = true;
            }
            if (keyHandler.consumeMenuRightPressed()) {
                audioManager.setMusicVolume(audioManager.musicVolume() + 1);
                changed = true;
            }
        } else if (settingsSelection == 1) {
            if (keyHandler.consumeMenuLeftPressed()) {
                audioManager.setEffectsVolume(audioManager.effectsVolume() - 1);
                changed = true;
            }
            if (keyHandler.consumeMenuRightPressed()) {
                audioManager.setEffectsVolume(audioManager.effectsVolume() + 1);
                changed = true;
            }
        } else if (settingsSelection == 2) {
            if (keyHandler.consumeMenuLeftPressed() || keyHandler.consumeMenuRightPressed() || keyHandler.consumeMenuConfirmPressed()) {
                fullscreenEnabled = !fullscreenEnabled;
                applyFullscreenSetting();
                changed = true;
            }
        } else if (settingsSelection == 3) {
            if (keyHandler.consumeMenuConfirmPressed()) {
                gameMode = GameMode.CONTROLS;
                return;
            }
        } else if (settingsSelection == 4) {
            if (keyHandler.consumeMenuConfirmPressed()) {
                gameMode = menuReturnMode;
                return;
            }
        }

        if (changed) {
            actionMessage = "Settings updated";
        }
    }

    private void updateControlsMode() {
        if (keyHandler.consumeMenuBackPressed() || keyHandler.consumePausePressed() || keyHandler.consumeMenuConfirmPressed()) {
            gameMode = GameMode.SETTINGS;
        }
    }

    private void activateTitleSelection() {
        switch (titleSelection) {
            case 0 -> gameMode = GameMode.PLAYING;
            case 1 -> openSettings(GameMode.TITLE);
            case 2 -> exitGame();
            default -> {
            }
        }
    }

    private void activatePauseSelection() {
        switch (pauseSelection) {
            case 0 -> gameMode = GameMode.PLAYING;
            case 1 -> openSettings(GameMode.PAUSED);
            case 2 -> gameMode = GameMode.TITLE;
            case 3 -> exitGame();
            default -> {
            }
        }
    }

    private void openSettings(GameMode returnMode) {
        menuReturnMode = returnMode;
        settingsSelection = 0;
        gameMode = GameMode.SETTINGS;
    }

    private void applyFullscreenSetting() {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (frame == null) {
            return;
        }

        if (fullscreenEnabled) {
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        } else {
            frame.setExtendedState(JFrame.NORMAL);
            frame.setSize(GameWindow.GAME_WIDTH, GameWindow.GAME_HEIGHT);
            frame.setLocationRelativeTo(null);
        }
        frame.revalidate();
    }

    private void exitGame() {
        gameThread = null;
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (frame != null) {
            frame.dispose();
        }
    }

    private int wrapSelection(int value, int size) {
        if (size <= 0) {
            return 0;
        }
        int wrapped = value % size;
        return wrapped < 0 ? wrapped + size : wrapped;
    }

    private void handleSlotSelection() {
        if (npcManager.hasActiveDialogue()) {
            return;
        }

        int selectedSlot = keyHandler.consumeSlotSelection();
        if (selectedSlot >= 0) {
            inventory.selectSlot(selectedSlot);
            Item selectedItem = inventory.getSelectedItem();
            actionMessage = selectedItem == null ? "Empty slot" : "Selected " + selectedItem.displayName();
            audioManager.playCue("confirm");
        }
    }

    private void handleInteraction() {
        if (!keyHandler.consumeInteractPressed()) {
            return;
        }

        Npc nearbyNpc = npcManager.getNearbyNpc(player);
        if (nearbyNpc != null) {
            npcManager.startDialogue(nearbyNpc, inventory, shopSystem, farmManager, progressionState, seasonManager.currentSeason());
            actionMessage = "Talking to " + nearbyNpc.name();
            audioManager.playCue("dialogue");
            return;
        }

        Item selectedItem = inventory.getSelectedItem();
        if (selectedItem == null) {
            actionMessage = "Empty slot";
            return;
        }

        if (selectedItem instanceof ToolItem toolItem) {
            int staminaCost = toolItem.tool().staminaCost();
            if (!staminaManager.canUse(staminaCost)) {
                actionMessage = "Too tired";
                audioManager.playCue("fail");
                return;
            }

            boolean handled = farmManager.useTool(player, toolItem, inventory);
            if (handled) {
                staminaManager.use(staminaCost);
                actionMessage = toolItem.tool().displayName() + " used";
                if (toolItem.tool() == Tool.HAND) {
                    progressionState.unlockAchievement(ProgressionState.Achievement.FIRST_HARVEST);
                }
                spawnActionFeedback(toolItem, true);
                audioManager.playCue(toolItem.tool() == Tool.HAND ? "harvest" : toolItem.tool() == Tool.WATERING_CAN ? "water" : "confirm");
            } else {
                actionMessage = "Nothing happened";
                spawnActionFeedback(toolItem, false);
                audioManager.playCue("fail");
            }
            return;
        }

        if (selectedItem instanceof SeedItem seedItem) {
            int staminaCost = 2;
            if (!staminaManager.canUse(staminaCost)) {
                actionMessage = "Too tired";
                audioManager.playCue("fail");
                return;
            }

            boolean handled = farmManager.plantSeed(player, seedItem, inventory);
            if (handled) {
                staminaManager.use(staminaCost);
                actionMessage = "Planted " + seedItem.displayName();
                spawnActionFeedback(seedItem, true);
                audioManager.playCue("plant");
            } else {
                actionMessage = "Need tilled soil";
                spawnActionFeedback(seedItem, false);
                audioManager.playCue("fail");
            }
            return;
        }
    }

    private void handleDialogueInput() {
        if (keyHandler.consumeInteractPressed()) {
            npcManager.advanceDialogue();
            if (!npcManager.hasActiveDialogue()) {
                actionMessage = "Conversation ended";
            }
            return;
        }

        int selectedOption = keyHandler.consumeSlotSelection();
        if (selectedOption >= 0) {
            String result = npcManager.chooseDialogueOption(selectedOption);
            if (result != null) {
                actionMessage = result;
                audioManager.playCue("confirm");
            }
        }
    }

    private void handleSaveLoadShortcuts() {
        int saveSlot = keyHandler.consumeSaveSlotSelection();
        if (saveSlot >= 0 && saveGame(saveSlot)) {
            actionMessage = "Saved slot " + saveSlot;
            audioManager.playCue("confirm");
        }

        int loadSlot = keyHandler.consumeLoadSlotSelection();
        if (loadSlot >= 0 && loadGame(loadSlot)) {
            actionMessage = "Loaded slot " + loadSlot;
            audioManager.playCue("confirm");
        }
    }

    private void spawnActionFeedback(Item item, boolean success) {
        int tileX = player.getInteractionTileX();
        int tileY = player.getInteractionTileY();
        int centerX = tileX * GameWindow.TILE_SIZE + GameWindow.TILE_SIZE / 2;
        int centerY = tileY * GameWindow.TILE_SIZE + GameWindow.TILE_SIZE / 2;

        if (success) {
            effectsManager.flash(new Color(255, 255, 255), 100);
            effectsManager.shake(2, 6);
            effectsManager.spawnBurst(centerX, centerY, new Color(245, 210, 95), 10);
        } else {
            effectsManager.flash(new Color(255, 80, 80), 80);
            effectsManager.spawnBurst(centerX, centerY, new Color(255, 120, 120), 6);
        }
    }

    private void completeDay(boolean slept) {
        farmManager.advanceDay(seasonManager.currentSeason());
        seasonManager.advanceDay();
        timeManager.advanceToNextMorning();
        weatherSystem.rollForNextDay(seasonManager.currentSeason(), random);
        staminaManager.restoreFull();
        if (weatherSystem.isRaining()) {
            farmManager.applyRain();
        }
        checkProgressionMilestones();
        actionMessage = slept ? "Slept until morning" : "A new day begins";
    }

    private boolean saveGame(int slotIndex) {
        return saveManager.save(slotIndex, new GameSaveData(
            player.snapshot(),
            inventory,
            timeManager.snapshot(),
            seasonManager.snapshot(),
            weatherSystem.snapshot(),
            farmManager.snapshot(),
            npcManager.snapshot(),
            progressionState.snapshot()
        ));
    }

    private boolean loadGame(int slotIndex) {
        GameSaveData saveData = saveManager.load(slotIndex);
        if (saveData == null) {
            actionMessage = "No save in slot " + slotIndex;
            return false;
        }

        player.restore(saveData.playerState());
        inventory.restoreFrom(saveData.inventory());
        timeManager.restore(saveData.timeState());
        seasonManager.restore(saveData.seasonState());
        weatherSystem.restore(saveData.weatherState());
        farmManager.restore(saveData.farmState());
        npcManager.restore(saveData.npcState());
        progressionState.restore(saveData.progressionState());

        if (weatherSystem.isRaining()) {
            farmManager.applyRain();
            audioManager.startRainAmbience();
            rainAmbienceStarted = true;
        } else {
            audioManager.stopRainAmbience();
            rainAmbienceStarted = false;
        }

        checkProgressionMilestones();

        return true;
    }

    private void checkProgressionMilestones() {
        if (timeManager.dayNumber() >= 5) {
            progressionState.unlockAchievement(ProgressionState.Achievement.FIVE_DAYS);
        }

        if (progressionState.unlockedCropTypes().size() == CropType.values().length) {
            progressionState.unlockAchievement(ProgressionState.Achievement.ALL_CROPS_UNLOCKED);
        }
    }

    private void updateCamera() {
        cameraX = player.getWorldX() - GameWindow.GAME_WIDTH / 2 + GameWindow.TILE_SIZE / 2;
        cameraY = player.getWorldY() - GameWindow.GAME_HEIGHT / 2 + GameWindow.TILE_SIZE / 2;
        cameraX = Math.max(0, Math.min(cameraX, tileManager.getWorldWidth() - GameWindow.GAME_WIDTH));
        cameraY = Math.max(0, Math.min(cameraY, tileManager.getWorldHeight() - GameWindow.GAME_HEIGHT));
    }

    private void updateHud() {
        hudState.setTimeLabel(timeManager.getFormattedTime());
        hudState.setDayLabel(timeManager.getDayLabel());
        hudState.setSeasonLabel(seasonManager.getLabel());
        hudState.setWeatherLabel(weatherSystem.getLabel());
        hudState.setStaminaLabel(staminaManager.currentStamina() + "/" + staminaManager.maxStamina());
        Item selectedItem = inventory.getSelectedItem();
        hudState.setToolLabel(selectedItem == null ? "None" : selectedItem.displayName());
        hudState.setItemLabel(selectedItem == null ? "None" : selectedItem.displayName() + " x" + inventory.getSelectedQuantity());
        hudState.setMessageLabel(npcManager.hasActiveDialogue() ? "Dialogue open" : actionMessage);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            frameShakeX = effectsManager.offsetX();
            frameShakeY = effectsManager.offsetY();

            drawFarm(g2);
            drawInteractionHighlight(g2);
            drawCharacters(g2);
            drawOverlay(g2);
            if (gameMode == GameMode.PLAYING || gameMode == GameMode.PAUSED) {
                drawHud(g2);
            }
            if (gameMode != GameMode.PLAYING) {
                drawMenuOverlay(g2);
            }
        } finally {
            g2.dispose();
        }
    }

    private void drawFarm(Graphics2D g2) {
        tileManager.draw(g2, cameraX + frameShakeX, cameraY + frameShakeY);
        farmManager.draw(g2, cameraX + frameShakeX, cameraY + frameShakeY);
    }

    private void drawInteractionHighlight(Graphics2D g2) {
        int tileX = player.getInteractionTileX();
        int tileY = player.getInteractionTileY();
        int screenX = tileX * GameWindow.TILE_SIZE - (cameraX + frameShakeX);
        int screenY = tileY * GameWindow.TILE_SIZE - (cameraY + frameShakeY);
        g2.setColor(new Color(255, 230, 120, 85));
        g2.fillRect(screenX, screenY, GameWindow.TILE_SIZE, GameWindow.TILE_SIZE);
        g2.setColor(new Color(255, 245, 180, 180));
        g2.drawRect(screenX, screenY, GameWindow.TILE_SIZE, GameWindow.TILE_SIZE);
    }

    private void drawCharacters(Graphics2D g2) {
        player.draw(g2, cameraX + frameShakeX, cameraY + frameShakeY);
        npcManager.draw(g2, cameraX + frameShakeX, cameraY + frameShakeY, player);
    }

    private void drawOverlay(Graphics2D g2) {
        int nightAlpha = timeManager.getNightOverlayAlpha();
        if (nightAlpha > 0) {
            g2.setColor(new Color(12, 16, 34, nightAlpha));
            g2.fillRect(0, 0, GameWindow.GAME_WIDTH, GameWindow.GAME_HEIGHT);
        }

        g2.setColor(new Color(seasonManager.currentSeason().tint().getRed(), seasonManager.currentSeason().tint().getGreen(), seasonManager.currentSeason().tint().getBlue(), 14));
        g2.fillRect(0, 0, GameWindow.GAME_WIDTH, GameWindow.GAME_HEIGHT);

        weatherSystem.applyAtmosphere(g2, GameWindow.GAME_WIDTH, GameWindow.GAME_HEIGHT);
    }

    private void drawHud(Graphics2D g2) {
        uiRenderer.drawHud(g2, hudState, inventory, npcManager);

        if (effectsManager.hasFlash()) {
            g2.setColor(new Color(
                effectsManager.flashColor().getRed(),
                effectsManager.flashColor().getGreen(),
                effectsManager.flashColor().getBlue(),
                effectsManager.flashAlpha()
            ));
            g2.fillRect(0, 0, GameWindow.GAME_WIDTH, GameWindow.GAME_HEIGHT);
        }
        effectsManager.draw(g2);
    }

    private void drawMenuOverlay(Graphics2D g2) {
        g2.setColor(new Color(8, 10, 12, 170));
        g2.fillRect(0, 0, GameWindow.GAME_WIDTH, GameWindow.GAME_HEIGHT);

        if (gameMode == GameMode.TITLE) {
            drawTitleMenu(g2);
        } else if (gameMode == GameMode.PAUSED) {
            drawPauseMenu(g2);
        } else if (gameMode == GameMode.SETTINGS) {
            drawSettingsMenu(g2);
        } else if (gameMode == GameMode.CONTROLS) {
            drawControlsMenu(g2);
        }
    }

    private void drawTitleMenu(Graphics2D g2) {
        drawMenuPanel(g2, "Java RPG Farming", "Press Enter to begin", TITLE_OPTIONS, titleSelection);
    }

    private void drawPauseMenu(Graphics2D g2) {
        drawMenuPanel(g2, "Paused", "ESC resumes the game", PAUSE_OPTIONS, pauseSelection);
    }

    private void drawSettingsMenu(Graphics2D g2) {
        int panelX = 220;
        int panelY = 80;
        int panelWidth = 520;
        int panelHeight = 360;
        g2.setColor(new Color(18, 24, 26, 230));
        g2.fillRoundRect(panelX, panelY, panelWidth, panelHeight, 18, 18);
        g2.setColor(new Color(248, 235, 200));
        g2.drawRoundRect(panelX, panelY, panelWidth, panelHeight, 18, 18);
        g2.setFont(new Font("Monospaced", Font.BOLD, 26));
        g2.drawString("Settings", panelX + 28, panelY + 42);
        g2.setFont(new Font("Monospaced", Font.PLAIN, 16));
        g2.drawString("Enter opens controls. Backspace returns.", panelX + 28, panelY + 70);

        int lineY = panelY + 118;
        for (int index = 0; index < SETTINGS_OPTIONS.length; index++) {
            boolean selected = index == settingsSelection;
            g2.setColor(selected ? new Color(255, 224, 135) : Color.WHITE);
            String label = switch (index) {
                case 0 -> SETTINGS_OPTIONS[index] + ": " + audioManager.musicVolume() + "/10";
                case 1 -> SETTINGS_OPTIONS[index] + ": " + audioManager.effectsVolume() + "/10";
                case 2 -> SETTINGS_OPTIONS[index] + ": " + (fullscreenEnabled ? "Fullscreen" : "Windowed");
                default -> SETTINGS_OPTIONS[index];
            };
            g2.drawString((selected ? "> " : "  ") + label, panelX + 32, lineY);
            lineY += 44;
        }

        g2.setFont(new Font("Monospaced", Font.PLAIN, 14));
        g2.setColor(new Color(220, 228, 230));
        g2.drawString("Left/Right adjust values. Enter selects Controls or Back, and toggles Fullscreen.", panelX + 28, panelY + panelHeight - 34);
    }

    private void drawControlsMenu(Graphics2D g2) {
        g2.setColor(new Color(18, 24, 26, 230));
        g2.fillRoundRect(180, 72, 600, 396, 18, 18);
        g2.setColor(new Color(248, 235, 200));
        g2.drawRoundRect(180, 72, 600, 396, 18, 18);
        g2.setFont(new Font("Monospaced", Font.BOLD, 26));
        g2.drawString("Controls", 210, 116);
        g2.setFont(new Font("Monospaced", Font.PLAIN, 17));
        g2.setColor(Color.WHITE);
        int y = 158;
        String[] lines = {
            "Movement: WASD",
            "Interact / Dialogue: E or Space",
            "Sleep: T",
            "Pause: Escape or P",
            "Menu Navigate: Arrow Keys",
            "Menu Adjust: Left / Right",
            "Confirm: Enter",
            "Back: Backspace or Escape",
            "Save Slots: Shift+F1 to Shift+F3",
            "Load Slots: F1 to F3"
        };
        for (String line : lines) {
            g2.drawString(line, 216, y);
            y += 30;
        }
        g2.setFont(new Font("Monospaced", Font.PLAIN, 14));
        g2.setColor(new Color(220, 228, 230));
        g2.drawString("Press Backspace, Escape, or Enter to return to settings.", 210, 432);
    }

    private void drawMenuPanel(Graphics2D g2, String title, String subtitle, String[] options, int selectedIndex) {
        int panelX = 250;
        int panelY = 96;
        int panelWidth = 460;
        int panelHeight = 320;
        g2.setColor(new Color(18, 24, 26, 235));
        g2.fillRoundRect(panelX, panelY, panelWidth, panelHeight, 18, 18);
        g2.setColor(new Color(248, 235, 200));
        g2.drawRoundRect(panelX, panelY, panelWidth, panelHeight, 18, 18);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.BOLD, 30));
        g2.drawString(title, panelX + 28, panelY + 44);
        g2.setFont(new Font("Monospaced", Font.PLAIN, 16));
        g2.drawString(subtitle, panelX + 28, panelY + 72);

        g2.setFont(new Font("Monospaced", Font.BOLD, 20));
        int y = panelY + 126;
        for (int index = 0; index < options.length; index++) {
            boolean selected = index == selectedIndex;
            g2.setColor(selected ? new Color(255, 224, 135) : Color.WHITE);
            g2.drawString((selected ? "> " : "  ") + options[index], panelX + 40, y);
            y += 46;
        }

        g2.setFont(new Font("Monospaced", Font.PLAIN, 14));
        g2.setColor(new Color(220, 228, 230));
        g2.drawString("Enter selects. Backspace or Escape returns.", panelX + 28, panelY + panelHeight - 26);
    }
}