package micropolisj.presentation.client.game;

import micropolisj.gameplay.tool.MicropolisTool;
import org.jspecify.annotations.Nullable;

/**
 * What the player has chosen to look at and build with: the tool, the tile in the middle of the
 * visible map and the tile size in pixels (zoom level). A front end stores it when the system may
 * end the app and restores it afterwards.
 *
 * @param tool the selected tool, or {@code null} before the first choice
 * @param centerX the column of the tile in the middle of the visible map
 * @param centerY the row of the tile in the middle of the visible map
 * @param tileSize the zoom level as the edge length of a tile in pixels
 */
public record PlayerView(@Nullable MicropolisTool tool, int centerX, int centerY, int tileSize) {}
