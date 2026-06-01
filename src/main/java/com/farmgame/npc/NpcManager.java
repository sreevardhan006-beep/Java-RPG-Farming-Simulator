package com.farmgame.npc;

import com.farmgame.economy.ShopSystem;
import com.farmgame.farm.FarmManager;
import com.farmgame.entities.Npc;
import com.farmgame.entities.Player;
import com.farmgame.inventory.Inventory;
import com.farmgame.save.ProgressionState;
import com.farmgame.simulation.Season;
import com.farmgame.simulation.TimeManager;

import java.awt.Graphics2D;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class NpcManager {
    private final List<Npc> npcs = new ArrayList<>();
    private DialogueSession dialogueSession;
    private DialogueContext dialogueContext;

    public void addNpc(Npc npc) {
        npcs.add(npc);
    }

    public List<Npc> npcs() {
        return List.copyOf(npcs);
    }

    public void update(TimeManager timeManager) {
        for (Npc npc : npcs) {
            npc.update(timeManager);
        }
    }

    public void draw(Graphics2D g2, int cameraX, int cameraY, Player player) {
        for (Npc npc : npcs) {
            npc.draw(g2, cameraX, cameraY);
            if (player != null && npc.canInteractWith(player.getTileX(), player.getTileY())) {
                g2.drawString("E", npc.getScreenX(cameraX) + 10, npc.getScreenY(cameraY) - 8);
            }
        }
    }

    public Npc getNearbyNpc(Player player) {
        for (Npc npc : npcs) {
            if (npc.canInteractWith(player.getTileX(), player.getTileY())) {
                return npc;
            }
        }
        return null;
    }

    public boolean hasActiveDialogue() {
        return dialogueSession != null && dialogueSession.node() != null;
    }

    public DialogueSession dialogueSession() {
        return dialogueSession;
    }

    public void startDialogue(Npc npc, Inventory inventory, ShopSystem shopSystem, FarmManager farmManager, ProgressionState progressionState, Season currentSeason) {
        if (npc == null) {
            return;
        }

        dialogueContext = new DialogueContext(npc, inventory, shopSystem, farmManager, progressionState, currentSeason);
        dialogueSession = new DialogueSession(npc, npc.startDialogue(dialogueContext));
    }

    public void advanceDialogue() {
        if (dialogueSession == null) {
            return;
        }

        if (dialogueSession.hasOptions()) {
            return;
        }

        dialogueSession.advanceLine();
        DialogueNode node = dialogueSession.node();
        if (node == null) {
            closeDialogue();
            return;
        }

        if (dialogueSession.visibleLines().size() >= node.lines().size() && node.options().isEmpty()) {
            closeDialogue();
        }
    }

    public String chooseDialogueOption(int optionIndex) {
        if (dialogueSession == null || !dialogueSession.hasOptions()) {
            return null;
        }

        DialogueNode node = dialogueSession.node();
        if (optionIndex < 0 || optionIndex >= node.options().size()) {
            return null;
        }

        DialogueAction action = node.options().get(optionIndex).action();
        DialogueNode nextNode = action.apply(dialogueContext);
        dialogueSession.npc().adjustRelationship(1);
        if (nextNode == null) {
            closeDialogue();
            return null;
        }

        dialogueSession.reset(nextNode);
        return dialogueSession.currentLine();
    }

    public void closeDialogue() {
        if (dialogueSession != null) {
            dialogueSession.close();
        }
        dialogueSession = null;
        dialogueContext = null;
    }

    public State snapshot() {
        List<NpcState> states = new ArrayList<>();
        for (Npc npc : npcs) {
            states.add(new NpcState(npc.npcType(), npc.name(), npc.getWorldX(), npc.getWorldY(), npc.getDirection(), npc.relationship()));
        }
        return new State(states);
    }

    public void restore(State state) {
        Map<String, NpcState> statesByKey = new HashMap<>();
        for (NpcState npcState : state.npcStates()) {
            statesByKey.put(npcState.npcType() + "|" + npcState.name(), npcState);
        }

        for (Npc npc : npcs) {
            NpcState npcState = statesByKey.get(npc.npcType() + "|" + npc.name());
            if (npcState != null) {
                npc.restoreState(npcState.worldX(), npcState.worldY(), npcState.direction(), npcState.relationship());
            }
        }
    }

    public record State(List<NpcState> npcStates) implements Serializable {
        private static final long serialVersionUID = 1L;

        public State {
            npcStates = List.copyOf(npcStates);
        }
    }

    public record NpcState(String npcType, String name, int worldX, int worldY, String direction, int relationship) implements Serializable {
        private static final long serialVersionUID = 1L;
    }
}