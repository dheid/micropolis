package micropolisj.presentation.client.score.accepting;

import micropolisj.presentation.client.newcity.FixedMap;

/**
 * A challenge that was taken up, as the "new city" window shows it.
 *
 * @param map the map and the difficulty to play
 * @param sentence what is compared and what is to beat
 */
public record AcceptedChallenge(FixedMap map, String sentence) {}
