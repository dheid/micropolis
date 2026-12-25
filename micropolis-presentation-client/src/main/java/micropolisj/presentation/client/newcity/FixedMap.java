package micropolisj.presentation.client.newcity;

/**
 * A map that is played at one difficulty only, such as the map of the week.
 *
 * @param map the map
 * @param level the difficulty it is played at
 */
public record FixedMap(NewMap map, int level) {}
