package micropolisj.presentation.client.newcity;

import java.util.function.IntConsumer;
import micropolisj.foundation.view.MapSource;

/** A map the player may choose, and what starts to play it at the given difficulty. */
public record NewMap(MapSource map, IntConsumer play) {}
