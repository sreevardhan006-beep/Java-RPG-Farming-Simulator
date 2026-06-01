package com.farmgame.npc;

@FunctionalInterface
public interface DialogueAction {
    DialogueNode apply(DialogueContext context);
}