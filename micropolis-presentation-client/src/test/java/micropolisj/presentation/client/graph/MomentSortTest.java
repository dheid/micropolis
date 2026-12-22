package micropolisj.presentation.client.graph;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import micropolisj.gameplay.statistics.ChronicleEvent;
import org.junit.jupiter.api.Test;

class MomentSortTest {
  private static List<ChronicleEvent> eventsOf(MomentSort sort) {
    return Arrays.stream(ChronicleEvent.values())
        .filter(event -> MomentSort.ofEvent(event) == sort)
        .toList();
  }

  @Test
  void countsTheCatastrophesAsDisasters() {
    assertThat(eventsOf(MomentSort.DISASTER))
        .containsExactly(
            ChronicleEvent.TORNADO,
            ChronicleEvent.EARTHQUAKE,
            ChronicleEvent.FLOOD,
            ChronicleEvent.MONSTER,
            ChronicleEvent.MELTDOWN,
            ChronicleEvent.FIRE);
  }

  @Test
  void countsTheChangesOfTheTaxAsDecisions() {
    assertThat(eventsOf(MomentSort.DECISION))
        .containsExactly(ChronicleEvent.TAXES_RAISED, ChronicleEvent.TAXES_LOWERED);
  }

  // listed one by one, so that a new event fails until it has a sort
  @Test
  void countsGrowthAndSolvedProblemsAsMilestones() {
    assertThat(eventsOf(MomentSort.MILESTONE))
        .containsExactly(
            ChronicleEvent.FOUNDED,
            ChronicleEvent.TOWN,
            ChronicleEvent.CITY,
            ChronicleEvent.CAPITAL,
            ChronicleEvent.METROPOLIS,
            ChronicleEvent.MEGALOPOLIS,
            ChronicleEvent.FIRST_SEAPORT,
            ChronicleEvent.FIRST_AIRPORT,
            ChronicleEvent.FIRST_STADIUM,
            ChronicleEvent.BUDGET_SURPLUS,
            ChronicleEvent.CRIME_SOLVED,
            ChronicleEvent.POLLUTION_SOLVED,
            ChronicleEvent.HOUSING_SOLVED,
            ChronicleEvent.TAXES_SOLVED,
            ChronicleEvent.TRAFFIC_SOLVED,
            ChronicleEvent.UNEMPLOYMENT_SOLVED,
            ChronicleEvent.FIRE_SOLVED);
  }
}
