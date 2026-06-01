package com.farmgame.npc;

import java.util.List;

public record DialogueNode(List<String> lines, List<DialogueOption> options) {
    public DialogueNode {
        lines = List.copyOf(lines);
        options = List.copyOf(options);
    }

    public static DialogueNode of(List<String> lines, List<DialogueOption> options) {
        return new DialogueNode(lines, options);
    }
}