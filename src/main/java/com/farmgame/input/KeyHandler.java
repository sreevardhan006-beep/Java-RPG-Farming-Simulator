package com.farmgame.input;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public final class KeyHandler extends KeyAdapter {
    private boolean upPressed;
    private boolean downPressed;
    private boolean leftPressed;
    private boolean rightPressed;
    private boolean interactPressed;
    private boolean sleepPressed;
    private boolean pausePressed;
    private boolean menuUpPressed;
    private boolean menuDownPressed;
    private boolean menuLeftPressed;
    private boolean menuRightPressed;
    private boolean menuConfirmPressed;
    private boolean menuBackPressed;
    private int slotSelection = -1;
    private int saveSlotSelection = -1;
    private int loadSlotSelection = -1;

    @Override
    public void keyPressed(KeyEvent event) {
        switch (event.getKeyCode()) {
            case KeyEvent.VK_W -> upPressed = true;
            case KeyEvent.VK_S -> downPressed = true;
            case KeyEvent.VK_A -> leftPressed = true;
            case KeyEvent.VK_D -> rightPressed = true;
            case KeyEvent.VK_E, KeyEvent.VK_SPACE -> interactPressed = true;
            case KeyEvent.VK_T -> sleepPressed = true;
            case KeyEvent.VK_ESCAPE, KeyEvent.VK_P -> pausePressed = true;
            case KeyEvent.VK_UP -> menuUpPressed = true;
            case KeyEvent.VK_DOWN -> menuDownPressed = true;
            case KeyEvent.VK_LEFT -> menuLeftPressed = true;
            case KeyEvent.VK_RIGHT -> menuRightPressed = true;
            case KeyEvent.VK_ENTER -> menuConfirmPressed = true;
            case KeyEvent.VK_BACK_SPACE -> menuBackPressed = true;
            case KeyEvent.VK_1 -> slotSelection = 0;
            case KeyEvent.VK_2 -> slotSelection = 1;
            case KeyEvent.VK_3 -> slotSelection = 2;
            case KeyEvent.VK_4 -> slotSelection = 3;
            case KeyEvent.VK_5 -> slotSelection = 4;
            case KeyEvent.VK_6 -> slotSelection = 5;
            case KeyEvent.VK_7 -> slotSelection = 6;
            case KeyEvent.VK_8 -> slotSelection = 7;
            case KeyEvent.VK_9 -> slotSelection = 8;
            case KeyEvent.VK_F1 -> {
                if (event.isShiftDown()) {
                    saveSlotSelection = 1;
                } else {
                    loadSlotSelection = 1;
                }
            }
            case KeyEvent.VK_F2 -> {
                if (event.isShiftDown()) {
                    saveSlotSelection = 2;
                } else {
                    loadSlotSelection = 2;
                }
            }
            case KeyEvent.VK_F3 -> {
                if (event.isShiftDown()) {
                    saveSlotSelection = 3;
                } else {
                    loadSlotSelection = 3;
                }
            }
            default -> {
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent event) {
        switch (event.getKeyCode()) {
            case KeyEvent.VK_W -> upPressed = false;
            case KeyEvent.VK_S -> downPressed = false;
            case KeyEvent.VK_A -> leftPressed = false;
            case KeyEvent.VK_D -> rightPressed = false;
            default -> {
            }
        }
    }

    public boolean upPressed() {
        return upPressed;
    }

    public boolean downPressed() {
        return downPressed;
    }

    public boolean leftPressed() {
        return leftPressed;
    }

    public boolean rightPressed() {
        return rightPressed;
    }

    public boolean consumeInteractPressed() {
        boolean wasPressed = interactPressed;
        interactPressed = false;
        return wasPressed;
    }

    public boolean consumeSleepPressed() {
        boolean wasPressed = sleepPressed;
        sleepPressed = false;
        return wasPressed;
    }

    public boolean consumePausePressed() {
        boolean wasPressed = pausePressed;
        pausePressed = false;
        return wasPressed;
    }

    public boolean consumeMenuUpPressed() {
        boolean wasPressed = menuUpPressed;
        menuUpPressed = false;
        return wasPressed;
    }

    public boolean consumeMenuDownPressed() {
        boolean wasPressed = menuDownPressed;
        menuDownPressed = false;
        return wasPressed;
    }

    public boolean consumeMenuLeftPressed() {
        boolean wasPressed = menuLeftPressed;
        menuLeftPressed = false;
        return wasPressed;
    }

    public boolean consumeMenuRightPressed() {
        boolean wasPressed = menuRightPressed;
        menuRightPressed = false;
        return wasPressed;
    }

    public boolean consumeMenuConfirmPressed() {
        boolean wasPressed = menuConfirmPressed;
        menuConfirmPressed = false;
        return wasPressed;
    }

    public boolean consumeMenuBackPressed() {
        boolean wasPressed = menuBackPressed;
        menuBackPressed = false;
        return wasPressed;
    }

    public int consumeSlotSelection() {
        int selectedSlot = slotSelection;
        slotSelection = -1;
        return selectedSlot;
    }

    public int consumeSaveSlotSelection() {
        int selectedSlot = saveSlotSelection;
        saveSlotSelection = -1;
        return selectedSlot;
    }

    public int consumeLoadSlotSelection() {
        int selectedSlot = loadSlotSelection;
        loadSlotSelection = -1;
        return selectedSlot;
    }
}