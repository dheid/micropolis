package micropolisj.presentation.client.notification;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;
import micropolisj.gameplay.ZoneStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ZoneStatusRowsTest {
  private static final int RESIDENTIAL = 10;
  private static final int MEDIUM_DENSITY = 2;
  private static final int LOWER_CLASS = 6;
  private static final int LIGHT_CRIME = 10;
  private static final int HEAVY_POLLUTION = 15;
  private static final int STABLE_GROWTH = 18;

  @BeforeEach
  void useEnglish() {
    Locale.setDefault(Locale.ENGLISH);
  }

  private static ZoneStatus zone(int building) {
    ZoneStatus zone = new ZoneStatus();
    zone.setBuilding(building);
    zone.setPopDensity(MEDIUM_DENSITY);
    zone.setLandValue(LOWER_CLASS);
    zone.setCrimeLevel(LIGHT_CRIME);
    zone.setPollution(HEAVY_POLLUTION);
    zone.setGrowthRate(STABLE_GROWTH);
    return zone;
  }

  @Test
  void listsTheSixFactsOfAZoneInOrder() {
    List<ZoneRow> rows = ZoneStatusRows.forZone(zone(RESIDENTIAL));

    assertThat(rows)
        .extracting(ZoneRow::label)
        .containsExactly("Zone:", "Density:", "Value:", "Crime:", "Pollution:", "Growth:");
  }

  @Test
  void namesTheBuildingAndTheLevels() {
    List<ZoneRow> rows = ZoneStatusRows.forZone(zone(RESIDENTIAL));

    assertThat(rows)
        .extracting(ZoneRow::value)
        .containsExactly("Residential", "Medium", "Lower Class", "Light", "Heavy", "Stable");
  }

  @Test
  void leavesTheBuildingEmptyWhereThereIsNone() {
    List<ZoneRow> rows = ZoneStatusRows.forZone(zone(-1));

    assertThat(rows.get(0).value()).isEmpty();
  }
}
