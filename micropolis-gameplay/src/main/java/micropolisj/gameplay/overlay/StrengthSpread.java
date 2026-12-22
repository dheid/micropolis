package micropolisj.gameplay.overlay;

import micropolisj.gameplay.CityMap;

/**
 * How the strength of one station spreads from its position into a grid. An interface, so that a
 * test can see whether a station was searched again.
 */
@FunctionalInterface
interface StrengthSpread {

  void spread(CityMap map, int xpos, int ypos, int strength, OverlayGrid target);
}
