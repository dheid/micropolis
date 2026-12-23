package micropolisj.presentation.client.tutorial.lesson;

import static micropolisj.foundation.map.ZoneType.COMMERCIAL;
import static micropolisj.foundation.map.ZoneType.RESIDENTIAL;
import static micropolisj.gameplay.tool.MicropolisTool.RAIL;
import static micropolisj.gameplay.tool.MicropolisTool.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.tutorial.LessonStep;
import micropolisj.presentation.client.tutorial.LessonTown;
import micropolisj.presentation.client.tutorial.SampleLesson;
import micropolisj.presentation.client.tutorial.StepCondition;
import org.junit.jupiter.api.Test;

/** Zones that stand side by side or on one road, read from the tiles. */
class ZoneLinksTest {
  private final LessonTown town = new LessonTown();

  private boolean holds(StepCondition condition) {
    town.start(SampleLesson.only(new LessonStep("condition", null, condition, List.of())));
    return town.shown().completed();
  }

  private void zone(MicropolisTool tool, int x, int y) {
    town.use(tool, x, y, x);
  }

  @Test
  void findsZonesSideBySideInOneRow() {
    zone(MicropolisTool.RESIDENTIAL, 15, 15);
    zone(MicropolisTool.COMMERCIAL, 18, 15);

    assertThat(holds(ZoneLinks.sideBySide(COMMERCIAL, RESIDENTIAL))).isTrue();
  }

  @Test
  void findsZonesSideBySideAboveEachOther() {
    zone(MicropolisTool.RESIDENTIAL, 15, 15);
    zone(MicropolisTool.COMMERCIAL, 17, 18);

    assertThat(holds(ZoneLinks.sideBySide(COMMERCIAL, RESIDENTIAL))).isTrue();
  }

  @Test
  void doesNotCountZonesThatMeetAtACorner() {
    zone(MicropolisTool.RESIDENTIAL, 15, 15);
    zone(MicropolisTool.COMMERCIAL, 18, 18);

    assertThat(holds(ZoneLinks.sideBySide(COMMERCIAL, RESIDENTIAL))).isFalse();
  }

  @Test
  void joinsZonesByOneRoadAlongBoth() {
    zone(MicropolisTool.RESIDENTIAL, 15, 15);
    zone(MicropolisTool.COMMERCIAL, 25, 15);
    town.use(ROADS, 15, 17, 25);

    assertThat(holds(ZoneLinks.joinedByRoad(COMMERCIAL, RESIDENTIAL))).isTrue();
  }

  @Test
  void doesNotJoinZonesOnRoadsOfTheirOwn() {
    zone(MicropolisTool.RESIDENTIAL, 15, 15);
    zone(MicropolisTool.COMMERCIAL, 25, 15);
    town.use(ROADS, 14, 17, 18);
    town.use(ROADS, 22, 17, 26);

    assertThat(holds(ZoneLinks.joinedByRoad(COMMERCIAL, RESIDENTIAL))).isFalse();
  }

  @Test
  void doesNotJoinZonesByRailAlone() {
    zone(MicropolisTool.RESIDENTIAL, 15, 15);
    zone(MicropolisTool.COMMERCIAL, 25, 15);
    town.use(RAIL, 15, 17, 25);

    assertThat(holds(ZoneLinks.joinedByRoad(COMMERCIAL, RESIDENTIAL))).isFalse();
  }

  @Test
  void asksOneAndTheSameZoneToHavePowerARoadAndContact() {
    // the homes have power from the plant beside them and a road
    zone(MicropolisTool.POWERPLANT, 11, 14);
    zone(MicropolisTool.RESIDENTIAL, 15, 15);
    town.use(ROADS, 15, 17, 30);
    // one shop touches them without a road, another stands apart on their road
    zone(MicropolisTool.COMMERCIAL, 15, 12);
    zone(MicropolisTool.COMMERCIAL, 25, 15);

    assertThat(holds(ZoneLinks.suppliedBeside(COMMERCIAL, RESIDENTIAL))).isFalse();
  }
}
