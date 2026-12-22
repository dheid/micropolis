package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.CHANNEL;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.sprite.AirplaneSprite;
import micropolisj.gameplay.sprite.HelicopterSprite;
import micropolisj.gameplay.sprite.ShipSprite;
import org.junit.jupiter.api.Test;

/** With the rule ships and aircraft turn only when their way asks for it. */
class SteadyCoursesTest {
  private static final int EAST = 3;

  /** A heading kept for no longer than this between two equal ones is a swing. */
  private static final int SWING_STEPS = 10;

  /** A new target soon after a turn may ask for the way back; without the rule it is dozens. */
  private static final long FEW_SWINGS = 5;

  private static CityParts city(long seed) {
    CityParts parts = TownFixture.flatParts(seed);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.STEADY_COURSES, /* on= */ true);
    return parts;
  }

  /** Moves the sprite once per animation frame, after which {@code eachStep} runs. */
  private static void travel(CityParts parts, Sprite sprite, int steps, Runnable eachStep) {
    for (int i = 0; i < steps; i++) {
      parts.getClock().animate();
      sprite.move();
      eachStep.run();
    }
  }

  /** How often the sprite turned to another heading and soon back again. */
  private static long swingsOf(CityParts parts, Sprite sprite, int steps) {
    List<Integer> frames = new ArrayList<>();
    travel(parts, sprite, steps, () -> frames.add(sprite.getFrame()));
    List<Integer> turns =
        IntStream.range(1, frames.size())
            .filter(i -> !frames.get(i).equals(frames.get(i - 1)))
            .boxed()
            .toList();
    return IntStream.range(1, turns.size())
        .filter(i -> turns.get(i) - turns.get(i - 1) <= SWING_STEPS)
        .filter(i -> frames.get(turns.get(i)).equals(frames.get(turns.get(i - 1) - 1)))
        .count();
  }

  @Test
  void aShipOnOpenWaterSailsStraightOn() {
    CityParts parts = city(1);
    IntStream.range(0, 120 * 100).forEach(i -> parts.getMap().setTile(i % 120, i / 120, CHANNEL));
    ShipSprite ship = new ShipSprite(parts, 20, 50, EAST);
    Set<Integer> headings = new HashSet<>();

    travel(parts, ship, 400, () -> headings.add(ship.getFrame()));

    assertThat(headings).containsExactly(EAST);
  }

  @Test
  void aHelicopterFliesOnOnceItReachedItsTarget() {
    CityParts parts = city(1);
    HelicopterSprite copter = new HelicopterSprite(parts, 60, 50);
    copter.setDestX(copter.getX());
    copter.setDestY(copter.getY());
    Set<CityLocation> visited = new HashSet<>();

    travel(
        parts,
        copter,
        1000,
        () -> visited.add(new CityLocation(copter.getX() / 16, copter.getY() / 16)));

    assertThat(visited).hasSizeGreaterThan(100);
  }

  @Test
  void anAirplaneHardlySwingsBetweenTwoHeadings() {
    CityParts parts = city(1);

    assertThat(swingsOf(parts, new AirplaneSprite(parts, 20, 20), 3000)).isLessThan(FEW_SWINGS);
  }

  @Test
  void aHelicopterHardlySwingsBetweenTwoHeadings() {
    CityParts parts = city(1);

    assertThat(swingsOf(parts, new HelicopterSprite(parts, 20, 20), 1400)).isLessThan(FEW_SWINGS);
  }
}
