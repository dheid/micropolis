package micropolisj.presentation.client.maplook;

/**
 * One puff of the {@link StillPlume}: its middle in tiles from the upper left corner of the tile of
 * the chimney, its diameter in tiles and its opacity, 0 to 255.
 */
public record PlumePuff(float centerX, float centerY, float diameter, int alpha) {}
