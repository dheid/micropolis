package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Two equal cities, one of which is told before every step that its whole map changed, so that it
 * walks its power grid anew every time.
 */
class PowerGridEquivalenceTest {

  private static final int TICKS = 300 * 16;

  /** How long the line is cut and then whole again, in steps. */
  private static final int CUT_EVERY = 640;

  private final CityParts remembering = TownFixture.flatParts(11);
  private final CityParts walking = TownFixture.flatParts(11);

  private static City town(CityParts parts, GameMode mode) {
    City city = new City(parts);
    city.getSettings().setMode(mode);
    return TownFixture.buildTown(city);
  }

  /** The line is cut and mended again, and a second plant comes. */
  private static void change(City city, int tick) {
    if (tick % CUT_EVERY == CUT_EVERY / 2) {
      TownFixture.build(city, MicropolisTool.BULLDOZER, 36, 25);
    } else if (tick % CUT_EVERY == 0) {
      TownFixture.build(city, MicropolisTool.WIRE, 36, 25);
    } else if (tick == TICKS / 2 + 1) {
      TownFixture.build(city, MicropolisTool.POWERPLANT, 50, 27);
    }
  }

  private boolean differ() {
    PowerGrid first = remembering.getPowerGrid();
    PowerGrid second = walking.getPowerGrid();
    for (int y = 0; y < remembering.getMap().getHeight(); y++) {
      for (int x = 0; x < remembering.getMap().getWidth(); x++) {
        if (first.isPowered(x, y) != second.isPowered(x, y)) {
          return true;
        }
      }
    }
    return first.getPowerUse() != second.getPowerUse();
  }

  @ParameterizedTest
  @EnumSource(GameMode.class)
  void rememberingTheWalkChangesNoPower(GameMode mode) {
    City rememberingCity = town(remembering, mode);
    City walkingCity = town(walking, mode);
    List<Integer> differing = new ArrayList<>();
    for (int tick = 0; tick < TICKS; tick++) {
      walking.getMapEvents().wholeMapChanged();
      change(rememberingCity, tick);
      change(walkingCity, tick);
      TownFixture.tick(rememberingCity, 1);
      TownFixture.tick(walkingCity, 1);
      if (differ()) {
        differing.add(tick);
      }
    }

    assertThat(differing).isEmpty();
  }
}
