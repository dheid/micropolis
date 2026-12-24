package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.IntStream;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.MapState;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.network.WeakSection;
import org.junit.jupiter.api.Test;

class WeakPointMapTest {

  @Test
  void explainsTheCrossOfTheModernPowerMap() {
    assertThat(WeakPointMap.forMap(MapState.POWER_OVERLAY, GameMode.MODERN, () -> false))
        .map(WeakPointMap::legendKey)
        .contains("legend.weak_power");
  }

  @Test
  void marksNothingOnTheClassicPowerMap() {
    assertThat(WeakPointMap.forMap(MapState.POWER_OVERLAY, GameMode.CLASSIC, () -> false))
        .isEmpty();
  }

  @Test
  void marksOnlyTheTwentyWeakPointsThatCutOffMostZones() {
    assertThat(WeakPointMap.marksOf(sectionsCuttingOff(21))).hasSize(20);
  }

  @Test
  void dropsTheWeakPointThatCutsOffFewestZones() {
    assertThat(WeakPointMap.marksOf(sectionsCuttingOff(21))).doesNotContain(new CityLocation(1, 0));
  }

  @Test
  void keepsTheSearchOrderForEqualNumbersOfZones() {
    assertThat(WeakPointMap.marksOf(equalSections(21, 3))).containsExactlyElementsOf(line(0, 19));
  }

  /**
   * Sections at {@code (1, 0)} to {@code (count, 0)}, cutting off as many zones as their number.
   */
  private static List<WeakSection> sectionsCuttingOff(int count) {
    return IntStream.rangeClosed(1, count)
        .mapToObj(n -> new WeakSection(n, List.of(new CityLocation(n, 0))))
        .toList();
  }

  /** Sections of the same size, one per tile from {@code (0, 0)} on, in search order. */
  private static List<WeakSection> equalSections(int count, int zones) {
    return IntStream.range(0, count)
        .mapToObj(x -> new WeakSection(zones, List.of(new CityLocation(x, 0))))
        .toList();
  }

  private static List<CityLocation> line(int from, int to) {
    return IntStream.rangeClosed(from, to).mapToObj(x -> new CityLocation(x, 0)).toList();
  }
}
