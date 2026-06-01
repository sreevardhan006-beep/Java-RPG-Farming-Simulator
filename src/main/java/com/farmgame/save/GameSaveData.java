package com.farmgame.save;

import com.farmgame.farm.FarmManager;
import com.farmgame.inventory.Inventory;
import com.farmgame.npc.NpcManager;
import com.farmgame.simulation.SeasonManager;
import com.farmgame.simulation.TimeManager;
import com.farmgame.simulation.WeatherSystem;

import java.io.Serializable;

public record GameSaveData(
    PlayerState playerState,
    Inventory inventory,
    TimeManager.State timeState,
    SeasonManager.State seasonState,
    WeatherSystem.State weatherState,
    FarmManager.State farmState,
    NpcManager.State npcState,
    ProgressionState.Snapshot progressionState
) implements Serializable {
    private static final long serialVersionUID = 1L;
}
