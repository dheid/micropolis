package micropolisj.presentation.client.photo;

/** A rectangle of the map in tiles: from the tile at {@code x} and {@code y}. */
public record PhotoArea(int x, int y, int tilesWide, int tilesHigh) {}
