package com.farmgame.entities;

import com.farmgame.npc.DialogueContext;
import com.farmgame.npc.DialogueNode;
import com.farmgame.npc.DialogueOption;
import com.farmgame.simulation.TimeManager;

import java.awt.Color;
import java.util.List;
import java.util.Random;

public final class VillagerNpc extends Npc {
    private final int minTileX;
    private final int maxTileX;
    private final int minTileY;
    private final int maxTileY;
    private final Random random = new Random();
    private int targetTileX;
    private int targetTileY;
    private int moveCooldown;

    public VillagerNpc(int tileX, int tileY, String name, int wanderRadius) {
        super(tileX, tileY, name, 1);
        minTileX = tileX - wanderRadius;
        maxTileX = tileX + wanderRadius;
        minTileY = tileY - wanderRadius;
        maxTileY = tileY + wanderRadius;
        targetTileX = tileX;
        targetTileY = tileY;
        speed = 1;

        setSprites(
            SpriteLoader.loadSprite("/sprites/npc/villager.png", new Color(145, 89, 168), new Color(233, 211, 255), "npc", 1),
            SpriteLoader.loadSprite("/sprites/npc/villager.png", new Color(145, 89, 168), new Color(233, 211, 255), "npc", 1),
            SpriteLoader.loadSprite("/sprites/npc/villager.png", new Color(145, 89, 168), new Color(233, 211, 255), "npc", 1),
            SpriteLoader.loadSprite("/sprites/npc/villager.png", new Color(145, 89, 168), new Color(233, 211, 255), "npc", 1),
            SpriteLoader.loadSprite("/sprites/npc/villager.png", new Color(145, 89, 168), new Color(233, 211, 255), "npc", 1),
            SpriteLoader.loadSprite("/sprites/npc/villager.png", new Color(145, 89, 168), new Color(233, 211, 255), "npc", 1),
            SpriteLoader.loadSprite("/sprites/npc/villager.png", new Color(145, 89, 168), new Color(233, 211, 255), "npc", 1),
            SpriteLoader.loadSprite("/sprites/npc/villager.png", new Color(145, 89, 168), new Color(233, 211, 255), "npc", 1)
        );
    }

    @Override
    public void update(TimeManager timeManager) {
        if (moveCooldown <= 0 && isAtTile(targetTileX, targetTileY)) {
            pickNewTarget();
            moveCooldown = 45 + random.nextInt(45);
        }

        if (moveCooldown > 0) {
            moveCooldown--;
        }

        moveTowardTile(targetTileX, targetTileY);
    }

    @Override
    public DialogueNode startDialogue(DialogueContext context) {
        String seasonLine = switch (context.currentSeason()) {
            case SPRING -> "Spring makes the fields look alive.";
            case SUMMER -> "The heat makes watering more important.";
            case FALL -> "Fall is the best season for heavier crops.";
            case WINTER -> "Winter is quiet, but planning still matters.";
        };
        return DialogueNode.of(
            List.of(
                "Hi neighbor.",
                "The village changes a little each day.",
                seasonLine,
                "What do you want to ask about?"
            ),
            List.of(
                new DialogueOption("Town life", ctx -> DialogueNode.of(
                    List.of("People trade at the stand after sunrise.", "Bring crops there if you want coins."),
                    List.of(new DialogueOption("Back", back -> startDialogue(back)))
                )),
                new DialogueOption("Farming tips", ctx -> DialogueNode.of(
                    List.of("Watering before noon helps crops grow.", "Different crops sell for different prices."),
                    List.of(new DialogueOption("Back", back -> startDialogue(back)))
                )),
                new DialogueOption("Bye", ctx -> null)
            )
        );
    }

    private void pickNewTarget() {
        targetTileX = random.nextInt(maxTileX - minTileX + 1) + minTileX;
        targetTileY = random.nextInt(maxTileY - minTileY + 1) + minTileY;
    }
}