package micropolisj.gameplay.overlay;

import lombok.Getter;
import micropolisj.gameplay.CityMap;

/** Searches the roads as the game does and counts the searches. */
final class CountingSpread implements StrengthSpread {

  private final RoadReach reach;

  @Getter private int count;

  CountingSpread(CityMap map) {
    reach = new RoadReach(map.getWidth(), map.getHeight());
  }

  @Override
  public void spread(CityMap map, int xpos, int ypos, int strength, OverlayGrid target) {
    count++;
    reach.spread(map, xpos, ypos, strength, target);
  }
}
