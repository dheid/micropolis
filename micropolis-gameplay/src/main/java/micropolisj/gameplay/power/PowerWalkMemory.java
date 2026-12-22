package micropolisj.gameplay.power;

import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.setting.CityRule;

/**
 * The inputs of the last walk of the power grid: the capacity, the plants in their order, the rules
 * of the walk and, by {@link CityMap#getPowerChanges}, the lines and plants on the map. While they
 * stay the same, another walk would find the same again. Whatever else the walk comes to depend on
 * must be compared too. Derived, so neither checkpoints nor city files keep it.
 */
@RequiredArgsConstructor
public final class PowerWalkMemory {
  /** Places kept before the array first grows. */
  private static final int INITIAL_PLANTS = 16;

  private final CityMap map;
  private final CitySettings settings;

  /** Whether the recorded walk had power enough; only then is it worth repeating. */
  @Setter private boolean sufficed;

  private int capacity;
  private int powerChanges;
  private boolean nearestFirst;
  private boolean separateGrids;

  /** The plants as {@code y * width + x}, in an array that only grows. */
  private int[] places = new int[INITIAL_PLANTS];

  private int count;

  /** Whether a walk with these inputs would find what the recorded one found. */
  public boolean isRepeat(int newCapacity, List<CityLocation> plants) {
    return sufficed
        && newCapacity == capacity
        && map.getPowerChanges() == powerChanges
        && settings.has(CityRule.NEAREST_POWER_FIRST) == nearestFirst
        && settings.has(CityRule.SEPARATE_POWER_GRIDS) == separateGrids
        && areRecorded(plants);
  }

  private boolean areRecorded(List<CityLocation> plants) {
    if (plants.size() != count) {
      return false;
    }
    for (int i = 0; i < count; i++) {
      if (placeOf(plants.get(i)) != places[i]) {
        return false;
      }
    }
    return true;
  }

  /**
   * Records the inputs of a walk that is about to be made, before it takes the plants. It is not
   * repeated until {@link #setSufficed} says so.
   */
  public void record(int newCapacity, List<CityLocation> plants) {
    sufficed = false;
    capacity = newCapacity;
    powerChanges = map.getPowerChanges();
    nearestFirst = settings.has(CityRule.NEAREST_POWER_FIRST);
    separateGrids = settings.has(CityRule.SEPARATE_POWER_GRIDS);
    count = plants.size();
    if (places.length < count) {
      places = Arrays.copyOf(places, 2 * count);
    }
    for (int i = 0; i < count; i++) {
      places[i] = placeOf(plants.get(i));
    }
  }

  private int placeOf(CityLocation plant) {
    return plant.getY() * map.getWidth() + plant.getX();
  }

  /** Makes the next walk happen, after others have written what the recorded one found. */
  public void forget() {
    sufficed = false;
    count = 0;
  }
}
