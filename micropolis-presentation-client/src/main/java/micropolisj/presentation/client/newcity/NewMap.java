package micropolisj.presentation.client.newcity;

import java.util.function.IntConsumer;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.generation.TerrainShares;

/**
 * A map the player may choose, its shares of water and forest, and what starts to play it at the
 * given difficulty.
 */
public record NewMap(MapSource map, TerrainShares shares, IntConsumer play) {}
