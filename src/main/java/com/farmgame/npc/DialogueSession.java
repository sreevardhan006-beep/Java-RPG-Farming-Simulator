package com.farmgame.npc;

import com.farmgame.entities.Npc;

import java.util.List;

public final class DialogueSession {
    private final Npc npc;
    private DialogueNode node;
    private int lineIndex;

    public DialogueSession(Npc npc, DialogueNode node) {
        this.npc = npc;
        this.node = node;
        this.lineIndex = 0;
    }

    public Npc npc() {
        return npc;
    }

    public DialogueNode node() {
        return node;
    }

    public boolean hasOptions() {
        return node != null && !node.options().isEmpty() && lineIndex >= node.lines().size() - 1;
    }

    public String currentLine() {
        if (node == null || node.lines().isEmpty()) {
            return "";
        }
        return node.lines().get(Math.min(lineIndex, node.lines().size() - 1));
    }

    public List<String> visibleLines() {
        if (node == null) {
            return List.of();
        }
        int endIndex = Math.min(lineIndex + 1, node.lines().size());
        return node.lines().subList(0, endIndex);
    }

    public void advanceLine() {
        if (node == null) {
            return;
        }

        if (lineIndex < node.lines().size() - 1) {
            lineIndex++;
        }
    }

    public void reset(DialogueNode nextNode) {
        node = nextNode;
        lineIndex = 0;
    }

    public void close() {
        node = null;
        lineIndex = 0;
    }
}