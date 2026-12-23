package micropolisj.presentation.client.tutorial.lesson;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.tutorial.LessonStep;
import micropolisj.presentation.client.tutorial.LessonTown;
import micropolisj.presentation.client.tutorial.SampleLesson;
import micropolisj.presentation.client.tutorial.StepCondition;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** The conditions about buildings, power and roads, read from the tiles. */
class CityConditionsTest {
  private final LessonTown town = new LessonTown();

  private boolean holds(StepCondition condition) {
    town.start(SampleLesson.only(new LessonStep("condition", null, condition, List.of())));
    return town.shown().completed();
  }

  @ParameterizedTest
  @EnumSource(names = {"POWERPLANT", "NUCLEAR", "WIND", "SOLAR"})
  void findsEveryKindOfPowerPlant(MicropolisTool plant) {
    plant.beginStroke(town.getCity().getToolTarget(), 30, 30).apply();

    assertThat(holds(CityConditions.powerPlant())).isTrue();
  }

  @Test
  void findsNoPowerPlantOnAnEmptyMap() {
    assertThat(holds(CityConditions.powerPlant())).isFalse();
  }

  @Test
  void tellsTheTypesOfZonesApart() {
    town.buildHomes();

    assertThat(holds(CityConditions.zone(ZoneType.INDUSTRIAL))).isFalse();
  }

  @ParameterizedTest
  @EnumSource(names = {"RESIDENTIAL", "COMMERCIAL", "INDUSTRIAL"})
  void findsEveryTypeOfZone(MicropolisTool zone) {
    zone.beginStroke(town.getCity().getToolTarget(), 30, 30).apply();

    assertThat(holds(CityConditions.zone(ZoneType.valueOf(zone.name())))).isTrue();
  }

  @Test
  void findsNoPoweredZoneWithoutALine() {
    town.buildPlant();
    town.buildHomes();

    assertThat(holds(CityConditions.poweredZone(ZoneType.RESIDENTIAL))).isFalse();
  }

  @Test
  void findsNoConnectedZoneWithoutARoad() {
    town.buildPlant();
    town.buildHomes();
    town.buildLine();

    assertThat(holds(CityConditions.connectedZone(ZoneType.RESIDENTIAL))).isFalse();
  }

  @Test
  void findsNoConnectedZoneWithoutPower() {
    town.buildHomes();
    town.buildRoad();

    assertThat(holds(CityConditions.connectedZone(ZoneType.RESIDENTIAL))).isFalse();
  }
}
