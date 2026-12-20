package micropolisj.presentation.client.history;

import micropolisj.gameplay.checkpoint.CityCheckpoint;

/** A moment of the city the player can return to. */
public record Moment(MomentKind kind, int cityTime, int population, CityCheckpoint checkpoint) {}
