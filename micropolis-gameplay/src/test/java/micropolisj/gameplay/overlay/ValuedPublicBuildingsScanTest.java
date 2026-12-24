package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.TileConstants.HOUSE;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The land value beside a hospital, a church and a stadium. */
class ValuedPublicBuildingsScanTest {

  private static final int X = 32;
  private static final int Y = 32;
  private static final int HOSPITAL_FIRST = 405;
  private static final int CHURCH_FIRST = 414;
  private static final int STADIUM_FIRST = 779;
  private static final int FULL_STADIUM_FIRST = 795;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);
  private final PollutionLandValueScan scan =
      new PollutionLandValueScan(
          parts.getMap(),
          new PopulationDensityScan(parts.getMap(), parts.getZones(), parts.getSettings()),
          new TrafficMap(parts.getMap().getWidth(), parts.getMap().getHeight()).getDensity(),
          new TrafficMap(parts.getMap().getWidth(), parts.getMap().getHeight()).getDensity(),
          city.getRandom(),
          city.getSettings());
  private final OverlayGrid crime =
      new OverlayGrid(parts.getMap().getWidth(), parts.getMap().getHeight(), OverlayGrid.HALF);

  ValuedPublicBuildingsScanTest() {
    city.getSettings().setMode(GameMode.MODERN);
  }

  private void build(int firstTile, int size) {
    for (int dx = 0; dx < size; dx++) {
      for (int dy = 0; dy < size; dy++) {
        parts.getMap().setTile(X + dx, Y + dy, (char) (firstTile + dx + dy * size));
      }
    }
  }

  private int landValueBeside() {
    scan.scan(crime, 0);
    scan.scan(crime, 0);
    return scan.getLandValue().valueAt(X, Y);
  }

  private int landValueWithAndWithoutTheRule(int firstTile, int size) {
    build(firstTile, size);
    int with = landValueBeside();
    city.getSettings().switchRule(CityRule.VALUED_PUBLIC_BUILDINGS, /* on= */ false);
    return with - landValueBeside();
  }

  @Test
  void aHospitalRaisesTheLandValue() {
    assertThat(landValueWithAndWithoutTheRule(HOSPITAL_FIRST, 3)).isPositive();
  }

  @Test
  void aChurchRaisesTheLandValue() {
    assertThat(landValueWithAndWithoutTheRule(CHURCH_FIRST, 3)).isPositive();
  }

  @Test
  void anEmptyStadiumRaisesTheLandValue() {
    assertThat(landValueWithAndWithoutTheRule(STADIUM_FIRST, 4)).isPositive();
  }

  @Test
  void aFullStadiumRaisesTheLandValue() {
    assertThat(landValueWithAndWithoutTheRule(FULL_STADIUM_FIRST, 4)).isPositive();
  }

  @Test
  void withTheRuleOffAHospitalValuesLikeAnyOtherBuilding() {
    city.getSettings().switchRule(CityRule.VALUED_PUBLIC_BUILDINGS, /* on= */ false);
    build(HOSPITAL_FIRST, 3);
    int hospital = landValueBeside();
    for (int dx = 0; dx < 3; dx++) {
      for (int dy = 0; dy < 3; dy++) {
        parts.getMap().setTile(X + dx, Y + dy, HOUSE);
      }
    }

    assertThat(hospital).isEqualTo(landValueBeside());
  }
}
