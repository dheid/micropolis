package micropolisj.presentation.client.audio;

import java.util.HashMap;
import java.util.Map;
import micropolisj.foundation.map.CityLocation;

/** The places whose explosions the sound of a disaster has just stood for. */
final class DisasterCover {
  // the four explosions of a meltdown are up to two tiles from the place it reports
  private static final int REACH = 2;
  // in city time: a crash explodes again a few steps after its report
  private static final int WEEKS = 1;

  private final Map<CityLocation, Integer> coveredAt = new HashMap<>();

  void cover(CityLocation place, int cityTime) {
    coveredAt.values().removeIf(week -> !isRecent(week, cityTime));
    coveredAt.put(place, cityTime);
  }

  boolean covers(CityLocation place, int cityTime) {
    return coveredAt.entrySet().stream()
        .anyMatch(
            covered -> isRecent(covered.getValue(), cityTime) && isNear(covered.getKey(), place));
  }

  void forget() {
    coveredAt.clear();
  }

  private static boolean isRecent(int week, int now) {
    return now >= week && now - week <= WEEKS;
  }

  private static boolean isNear(CityLocation one, CityLocation other) {
    return Math.abs(one.getX() - other.getX()) <= REACH
        && Math.abs(one.getY() - other.getY()) <= REACH;
  }
}
