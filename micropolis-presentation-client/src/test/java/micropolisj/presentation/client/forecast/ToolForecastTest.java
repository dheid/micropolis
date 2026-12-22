package micropolisj.presentation.client.forecast;

import static micropolisj.presentation.client.forecast.ForecastTown.GAP;
import static micropolisj.presentation.client.forecast.ForecastTown.forecast;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolResult;
import org.junit.jupiter.api.Test;

/** What a forecast reports, computed on the thread of the caller. */
class ToolForecastTest {
  private static final int WEEKS = 4;

  private final ForecastTown town = new ForecastTown();

  private static ForecastOutcome wire(CityCheckpoint checkpoint) {
    return forecast(Runnable::run, checkpoint, MicropolisTool.WIRE, GAP, WEEKS);
  }

  @Test
  void countsTheZonesThatAPowerLineLights() {
    assertThat(wire(town.moment()).unpoweredZones())
        .isEqualTo(new Difference(-4, /* clear= */ true));
  }

  @Test
  void reportsThatTheToolWasApplied() {
    assertThat(wire(town.moment()).result()).isEqualTo(ToolResult.SUCCESS);
  }

  @Test
  void reportsAToolThatTheCityCannotAfford() {
    town.getCity().getBudget().setTotalFunds(0);

    assertThat(wire(town.moment()).result()).isEqualTo(ToolResult.INSUFFICIENT_FUNDS);
  }

  @Test
  void leavesThePlayedCityAsItWas() {
    CityCheckpoint checkpoint = town.moment();
    City twin = new City(new Random(2));
    twin.getStorage().getCheckpoints().restore(checkpoint);

    wire(checkpoint);

    assertThat(town.moment()).isEqualTo(twin.getStorage().getCheckpoints().capture());
  }

  @Test
  void givesTheSameAnswerForTheSameCheckpoint() {
    CityCheckpoint checkpoint = town.moment();

    assertThat(wire(checkpoint)).isEqualTo(wire(checkpoint));
  }
}
