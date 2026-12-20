package micropolisj.gameplay.checkpoint;

import com.google.common.primitives.ImmutableIntArray;
import micropolisj.gameplay.persistence.CityRecord;

/**
 * A city at one moment.
 *
 * @param randomSeed the seed the generator of the city continues from
 * @param values what a city file keeps besides the history and the map
 * @param state everything else, in the order its parts wrote it
 */
public record CityCheckpoint(long randomSeed, CityRecord values, ImmutableIntArray state) {}
