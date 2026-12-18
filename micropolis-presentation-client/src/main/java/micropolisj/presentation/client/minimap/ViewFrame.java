package micropolisj.presentation.client.minimap;

/**
 * The part of the city that the main map shows, which the small map frames.
 *
 * @param x the left edge, in tiles
 * @param y the upper edge, in tiles
 * @param width the width, in tiles
 * @param height the height, in tiles
 */
public record ViewFrame(double x, double y, double width, double height) {}
