package micropolisj.gameplay.checkpoint;

import com.google.common.primitives.ImmutableIntArray;
import micropolisj.gameplay.persistence.CityRecord;
import micropolisj.gameplay.state.StateLayout;

/**
 * A city at one moment.
 *
 * @param randomSeed the seed the generator of the city continues from
 * @param values what a city file keeps besides the history and the map
 * @param layout which parts the state holds; an earlier one, if a file of an earlier game kept it
 * @param state everything else, in the order its parts wrote it
 */
public record CityCheckpoint(
    long randomSeed, CityRecord values, StateLayout layout, ImmutableIntArray state) {}
