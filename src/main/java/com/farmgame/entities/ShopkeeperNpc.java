package com.farmgame.entities;

import com.farmgame.crops.CropType;
import com.farmgame.farm.Tool;
import com.farmgame.npc.DialogueContext;
import com.farmgame.npc.DialogueNode;
import com.farmgame.npc.DialogueOption;
import com.farmgame.simulation.TimeManager;

import java.awt.Color;
import java.util.List;

public final class ShopkeeperNpc extends Npc {
    private final int homeTileX;
    private final int homeTileY;
    private final int shopTileX;
    private final int shopTileY;
    private final int lunchTileX;
    private final int lunchTileY;

    public ShopkeeperNpc(int tileX, int tileY) {
        super(tileX, tileY, "Mara", 1);
        homeTileX = tileX;
        homeTileY = tileY;
        shopTileX = tileX + 3;
        shopTileY = tileY - 4;
        lunchTileX = tileX + 1;
        lunchTileY = tileY - 2;
        speed = 2;

        setSprites(
            SpriteLoader.loadSprite("/sprites/npc/shopkeeper.png", new Color(186, 126, 56), new Color(243, 209, 140), "npc", 1),
            SpriteLoader.loadSprite("/sprites/npc/shopkeeper.png", new Color(186, 126, 56), new Color(243, 209, 140), "npc", 1),
            SpriteLoader.loadSprite("/sprites/npc/shopkeeper.png", new Color(186, 126, 56), new Color(243, 209, 140), "npc", 1),
            SpriteLoader.loadSprite("/sprites/npc/shopkeeper.png", new Color(186, 126, 56), new Color(243, 209, 140), "npc", 1),
            SpriteLoader.loadSprite("/sprites/npc/shopkeeper.png", new Color(186, 126, 56), new Color(243, 209, 140), "npc", 1),
            SpriteLoader.loadSprite("/sprites/npc/shopkeeper.png", new Color(186, 126, 56), new Color(243, 209, 140), "npc", 1),
            SpriteLoader.loadSprite("/sprites/npc/shopkeeper.png", new Color(186, 126, 56), new Color(243, 209, 140), "npc", 1),
            SpriteLoader.loadSprite("/sprites/npc/shopkeeper.png", new Color(186, 126, 56), new Color(243, 209, 140), "npc", 1)
        );
    }

    @Override
    public void update(TimeManager timeManager) {
        int hour = timeManager.getHour();
        if (hour < 8) {
            moveTowardTile(homeTileX, homeTileY);
        } else if (hour < 12) {
            moveTowardTile(shopTileX, shopTileY);
        } else if (hour < 14) {
            moveTowardTile(lunchTileX, lunchTileY);
        } else if (hour < 18) {
            moveTowardTile(shopTileX, shopTileY);
        } else {
            moveTowardTile(homeTileX, homeTileY);
        }
    }

    @Override
    public DialogueNode startDialogue(DialogueContext context) {
        return DialogueNode.of(
            List.of(
                "Welcome to the farm stand.",
                "I buy crops, sell supplies, and help expand farms.",
                "What do you need?"
            ),
            List.of(
                new DialogueOption("Buy", ctx -> createBuyMenu(ctx)),
                new DialogueOption("Sell", ctx -> createSellMenu(ctx)),
                new DialogueOption("Talk", ctx -> DialogueNode.of(
                    List.of("Stay a while.", "Seeds grow fastest when watered before noon."),
                    List.of(new DialogueOption("Back", back -> startDialogue(back)))
                )),
                new DialogueOption("Leave", ctx -> null)
            )
        );
    }

    private DialogueNode createBuyMenu(DialogueContext context) {
        return DialogueNode.of(
            List.of("What would you like to buy?"),
            List.of(
                seedOption("Turnip", CropType.TURNIP),
                seedOption("Carrot", CropType.CARROT),
                seedOption("Potato", CropType.POTATO),
                seedOption("Lettuce", CropType.LETTUCE),
                unlockOption("Strawberry", CropType.STRAWBERRY, 90),
                unlockOption("Corn", CropType.CORN, 140),
                unlockOption("Pumpkin", CropType.PUMPKIN, 180),
                new DialogueOption("Hoe - 20g", ctx -> createPurchaseResult("Hoe purchased.", ctx.shopSystem().buyTool(ctx.inventory(), Tool.HOE))),
                new DialogueOption("Watering can - 25g", ctx -> createPurchaseResult("Watering can purchased.", ctx.shopSystem().buyTool(ctx.inventory(), Tool.WATERING_CAN))),
                new DialogueOption("Backpack upgrade - 60g", ctx -> createPurchaseResult("Backpack upgraded.", ctx.shopSystem().purchaseUpgrade(ctx.inventory(), 60, 3))),
                new DialogueOption("Farm expansion - 120g", ctx -> createExpansionResult(ctx)),
                new DialogueOption("Back", ctx -> startDialogue(ctx))
            )
        );
    }

    private DialogueNode createSellMenu(DialogueContext context) {
        return DialogueNode.of(
            List.of("I can take any harvested crops off your hands."),
            List.of(
                new DialogueOption("Sell all crops", ctx -> createSellResult(ctx, ctx.shopSystem().sellAllCrops(ctx.inventory()))),
                new DialogueOption("Back", ctx -> startDialogue(ctx))
            )
        );
    }

    private DialogueOption seedOption(String label, CropType cropType) {
        return new DialogueOption(label + " seeds x3 - " + (cropType.seedPrice() * 3) + "g", ctx -> {
            if (!cropType.isAvailableIn(ctx.currentSeason())) {
                return createPurchaseResult(cropType.displayName() + " is not in season.", false);
            }
            if (!ctx.progressionState().isCropUnlocked(cropType)) {
                return createPurchaseResult(cropType.displayName() + " is locked.", false);
            }
            return createPurchaseResult(cropType.displayName() + " seeds added.", ctx.shopSystem().buySeeds(ctx.inventory(), cropType, 3));
        });
    }

    private DialogueOption unlockOption(String label, CropType cropType, int price) {
        return new DialogueOption("Unlock " + label + " seeds - " + price + "g", ctx -> {
            if (ctx.progressionState().isCropUnlocked(cropType)) {
                return createPurchaseResult(label + " is already unlocked.", true);
            }
            boolean bought = ctx.inventory().spendCoins(price);
            if (bought) {
                ctx.progressionState().unlockCrop(cropType);
            }
            return createPurchaseResult(label + " unlocked.", bought);
        });
    }

    private DialogueNode createExpansionResult(DialogueContext context) {
        boolean expanded = context.inventory().spendCoins(120);
        if (expanded && context.farmManager() != null) {
            context.farmManager().expandArea(2, 1);
            context.progressionState().expandFarm();
            context.progressionState().unlockAchievement(com.farmgame.save.ProgressionState.Achievement.FIRST_EXPANSION);
        }
        return DialogueNode.of(
            List.of(expanded ? "The farm has room for more rows." : "You need more coins or space."),
            List.of(
                new DialogueOption("Back", ctx -> createBuyMenu(ctx)),
                new DialogueOption("Leave", ctx -> null)
            )
        );
    }

    private DialogueNode createPurchaseResult(String successMessage, boolean success) {
        String message = success ? successMessage : "You need more coins or space.";
        return DialogueNode.of(
            List.of(message),
            List.of(
                new DialogueOption("Back", ctx -> createBuyMenu(ctx)),
                new DialogueOption("Leave", ctx -> null)
            )
        );
    }

    private DialogueNode createSellResult(DialogueContext context, int coinsEarned) {
        if (coinsEarned > 0) {
            context.progressionState().unlockAchievement(com.farmgame.save.ProgressionState.Achievement.FIRST_SALE);
        }
        String message = coinsEarned > 0 ? "Sold crops for " + coinsEarned + " coins." : "You do not have crops to sell.";
        return DialogueNode.of(
            List.of(message),
            List.of(
                new DialogueOption("Back", ctx -> createSellMenu(ctx)),
                new DialogueOption("Leave", ctx -> null)
            )
        );
    }
}