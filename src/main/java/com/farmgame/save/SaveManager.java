package com.farmgame.save;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class SaveManager {
    private static final int MAX_SLOTS = 3;

    private final Path saveDirectory;

    public SaveManager(Path saveDirectory) {
        this.saveDirectory = saveDirectory;
    }

    public boolean save(int slotIndex, GameSaveData saveData) {
        if (!isValidSlot(slotIndex) || saveData == null) {
            return false;
        }

        try {
            Files.createDirectories(saveDirectory);
            Path tempFile = Files.createTempFile(saveDirectory, "slot-" + slotIndex + "-", ".tmp");
            try (ObjectOutputStream outputStream = new ObjectOutputStream(Files.newOutputStream(tempFile))) {
                outputStream.writeObject(saveData);
            }

            Files.move(tempFile, slotFile(slotIndex), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            return true;
        } catch (IOException exception) {
            return false;
        }
    }

    public GameSaveData load(int slotIndex) {
        if (!isValidSlot(slotIndex) || !Files.exists(slotFile(slotIndex))) {
            return null;
        }

        try (ObjectInputStream inputStream = new ObjectInputStream(Files.newInputStream(slotFile(slotIndex)))) {
            Object loaded = inputStream.readObject();
            return loaded instanceof GameSaveData saveData ? saveData : null;
        } catch (IOException | ClassNotFoundException exception) {
            return null;
        }
    }

    public boolean hasSave(int slotIndex) {
        return isValidSlot(slotIndex) && Files.exists(slotFile(slotIndex));
    }

    public int maxSlots() {
        return MAX_SLOTS;
    }

    public Path slotFile(int slotIndex) {
        return saveDirectory.resolve("slot-" + slotIndex + ".sav");
    }

    private boolean isValidSlot(int slotIndex) {
        return slotIndex >= 1 && slotIndex <= MAX_SLOTS;
    }
}
