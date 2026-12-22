package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.CHURCH;
import static micropolisj.foundation.map.TileConstants.HOSPITAL;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.random.RandomGenerator;
import java.util.stream.Stream;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.FlatParts;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The rule STEADY_SERVICES: a hospital or a church goes only when there are two too many (#1413).
 */
class SteadyServicesTest {

  // x + y is a multiple of 32, so the timing checks fire at city time 0
  private static final int X = 32;
  private static final int Y = 32;
  private static final int MANY_SCANS = 5_000;
  private static final String SERVICE_KINDS = "serviceKinds";

  private static Stream<Arguments> serviceKinds() {
    return Stream.of(
        Arguments.of(HOSPITAL, CensusCounter.HOSPITAL), Arguments.of(CHURCH, CensusCounter.CHURCH));
  }

  /**
   * A flat city without residents, with {@code count} buildings of the kind and the needs assessed.
   */
  private static CityParts cityWith(
      RandomGenerator random, char center, CensusCounter counter, int count, boolean rule) {
    CityParts parts = FlatParts.drawing(random);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.STEADY_SERVICES, /* on= */ rule);
    parts.getMap().setTile(X, Y, center);
    parts.getCensus().add(counter, count);
    parts.getCensus().assessNeeds();
    return parts;
  }

  private static void scanRepeatedly(CityParts parts, int times) {
    HospitalChurch zone = new HospitalChurch(parts);
    for (int i = 0; i < times; i++) {
      zone.processTile(X, Y);
    }
  }

  @ParameterizedTest
  @MethodSource(SERVICE_KINDS)
  void oneTooManyStaysWithTheRule(char center, CensusCounter counter) {
    CityParts parts = cityWith(new Random(41), center, counter, 1, /* rule= */ true);

    scanRepeatedly(parts, MANY_SCANS);

    assertThat(parts.getMap().getTile(X, Y)).isEqualTo(center);
  }

  @ParameterizedTest
  @MethodSource(SERVICE_KINDS)
  void oneTooManyDrawsNoRandomNumberWithTheRule(char center, CensusCounter counter) {
    ScriptedDraws draws = new ScriptedDraws();
    CityParts parts = cityWith(draws, center, counter, 1, /* rule= */ true);

    scanRepeatedly(parts, MANY_SCANS);

    assertThat(draws.bounds()).isEmpty();
  }

  @ParameterizedTest
  @MethodSource(SERVICE_KINDS)
  void twoTooManyIsReplacedWithTheRule(char center, CensusCounter counter) {
    CityParts parts = cityWith(new Random(42), center, counter, 2, /* rule= */ true);

    scanRepeatedly(parts, MANY_SCANS);

    assertThat(parts.getMap().getTile(X, Y)).isEqualTo(RESCLR);
  }

  @ParameterizedTest
  @MethodSource(SERVICE_KINDS)
  void oneTooManyIsReplacedWithoutTheRule(char center, CensusCounter counter) {
    CityParts parts = cityWith(new Random(43), center, counter, 1, /* rule= */ false);

    scanRepeatedly(parts, MANY_SCANS);

    assertThat(parts.getMap().getTile(X, Y)).isEqualTo(RESCLR);
  }
}
