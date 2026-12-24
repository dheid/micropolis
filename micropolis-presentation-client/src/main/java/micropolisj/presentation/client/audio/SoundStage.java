package micropolisj.presentation.client.audio;

import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.audio.SoundFamily;
import micropolisj.foundation.audio.SoundPlacement;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;

/**
 * Places the sounds of the city around the player, as seen from the visible part of the map. A
 * sound in view is panned by where it is across the view. Outside the view it first loses its high
 * frequencies and then gets quieter with its distance to the edge.
 */
@RequiredArgsConstructor
public final class SoundStage {
  /** Never on one ear alone, which is unpleasant and lost on who hears on one side only. */
  private static final float WIDEST_PAN = 0.7f;

  // distances in tiles from the edge of the view
  private static final float DULL_DISTANCE = 10;
  private static final float QUIETEST_DISTANCE = 30;
  private static final float EARSHOT = 40;

  /** How loud a sound stays when it is quietest, as long as it is heard at all. */
  private static final float FLOOR = 0.25f;

  private final Supplier<CityRect> visibleTiles;

  /**
   * Where the sound of that family is heard from, if it happens at {@code location}. It is in the
   * middle, full and bright, if its family has no place, if the classic sounds play, whose game
   * knew no direction, or if the map is not shown yet.
   */
  public SoundPlacement placementOf(CityLocation location, SoundFamily family, SoundSet set) {
    CityRect view = visibleTiles.get();
    if (!family.placed()
        || SoundSet.classic().equals(set)
        || view.getWidth() <= 0
        || view.getHeight() <= 0) {
      return SoundPlacement.CENTRED;
    }
    float distance = distanceToView(location, view);
    // what must not be missed stays audible however far away it is
    if (distance > EARSHOT && !family.neverDropped()) {
      return new SoundPlacement(pan(location, view), 0, 0);
    }
    return new SoundPlacement(pan(location, view), level(distance), highs(distance));
  }

  private static float pan(CityLocation location, CityRect view) {
    float half = view.getWidth() / 2f;
    float fromMiddle = (location.getX() + 0.5f - view.getX() - half) / half;
    return WIDEST_PAN * Math.clamp(fromMiddle, -1, 1);
  }

  private static float distanceToView(CityLocation location, CityRect view) {
    int across = beyond(location.getX(), view.getX(), view.getWidth());
    int down = beyond(location.getY(), view.getY(), view.getHeight());
    return (float) Math.hypot(across, down);
  }

  /** How many tiles {@code at} lies outside the run of {@code length} tiles from {@code first}. */
  private static int beyond(int at, int first, int length) {
    return Math.max(0, Math.max(first - at, at - (first + length - 1)));
  }

  private static float level(float distance) {
    return 1 - (1 - FLOOR) * Math.min(1, distance / QUIETEST_DISTANCE);
  }

  private static float highs(float distance) {
    return Math.max(0, 1 - distance / DULL_DISTANCE);
  }
}
