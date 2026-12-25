package micropolisj.presentation.client.score.weekly;

import micropolisj.presentation.client.newcity.FixedMap;

/**
 * The map of the week as the "new city" window shows it.
 *
 * @param week the ISO week, such as {@code 2027-W03}
 * @param map the map, which is played at the difficulty of the week
 * @param sentence what is fixed for everybody who plays it
 */
public record WeeklyCity(String week, FixedMap map, String sentence) {}
