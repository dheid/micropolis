package micropolisj.engine;

/** Footprint of a building; {@code members} are its tile numbers, row by row. */
public record BuildingInfo(int width, int height, short[] members) {}
