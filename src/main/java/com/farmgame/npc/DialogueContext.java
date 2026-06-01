package com.farmgame.npc;

import com.farmgame.economy.ShopSystem;
import com.farmgame.farm.FarmManager;
import com.farmgame.entities.Npc;
import com.farmgame.inventory.Inventory;
import com.farmgame.save.ProgressionState;
import com.farmgame.simulation.Season;

public record DialogueContext(Npc npc, Inventory inventory, ShopSystem shopSystem, FarmManager farmManager, ProgressionState progressionState, Season currentSeason) {
}