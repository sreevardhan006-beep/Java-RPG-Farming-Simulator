package com.farmgame.simulation;

public record TimeAdvanceResult(boolean minuteAdvanced, boolean hourAdvanced, boolean dayEndTriggered) {
}