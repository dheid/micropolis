package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

/**
 * Guards against the rail-only city, the exploit of the original in which one track without
 * stations, instead of roads, gives the larger city. The land value is left out on purpose, because
 * the abandoned rail city keeps clean, dear land (#1305).
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RailOnlyCityTest {

  private static final long SEED = 4;

  private static final int YEARS = 20;

  private static final int WEEKS_PER_YEAR = 48;

  private static final int STEPS_PER_WEEK = 16;

  private static final int TICKS_PER_STEP = 2;

  /** The step of a week after which the census has counted the whole map. */
  private static final int LAST_STEP = STEPS_PER_WEEK - 1;

  private static final int LINE_Y = 50;

  private static final int LINE_FROM = 33;

  private static final int LINE_TO = 68;

  private static final int ZONES_PER_ROW = 12;

  private static final MicropolisTool[] ZONES = {
    MicropolisTool.RESIDENTIAL, MicropolisTool.COMMERCIAL,
    MicropolisTool.RESIDENTIAL, MicropolisTool.INDUSTRIAL
  };

  private final int roadResidents = residentsAfterYears(MicropolisTool.ROADS);

  private final int railResidents = residentsAfterYears(MicropolisTool.RAIL);

  /** A coal plant and two rows of zones along one line, in the modern mode without disasters. */
  private static int residentsAfterYears(MicropolisTool line) {
    CityParts parts = TownFixture.flatParts(SEED);
    parts.getSettings().toggleDisasters();
    parts.getSettings().setMode(GameMode.MODERN);
    City city = new City(parts);
    TownFixture.buildOk(city, MicropolisTool.POWERPLANT, LINE_FROM - 3, LINE_Y);
    for (int x = LINE_FROM; x <= LINE_TO; x++) {
      TownFixture.buildOk(city, line, x, LINE_Y);
    }
    for (int i = 0; i < ZONES_PER_ROW; i++) {
      int x = LINE_FROM + 1 + i * 3;
      TownFixture.buildOk(city, ZONES[i % ZONES.length], x, LINE_Y - 2);
      TownFixture.buildOk(city, ZONES[i % ZONES.length], x, LINE_Y + 2);
    }
    TownFixture.tick(city, (YEARS * WEEKS_PER_YEAR * STEPS_PER_WEEK + LAST_STEP) * TICKS_PER_STEP);
    return parts.getCensus().get(CensusCounter.RESIDENTIAL_POPULATION);
  }

  @Test
  void railCityHasNoMoreResidentsThanRoadCity() {
    assertThat(railResidents).isLessThanOrEqualTo(roadResidents);
  }

  @Test
  void roadCityHasResidents() {
    assertThat(roadResidents).isPositive();
  }
}
