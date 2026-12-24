package micropolisj.presentation.client.forecast;

import static micropolisj.presentation.client.forecast.ForecastTown.click;
import static micropolisj.presentation.client.forecast.PreviewedTown.FREE;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** Which strokes of the player are forecast instead of built. */
class PreviewModeTest {
  /** On the houses of the town. */
  private static final CityLocation TAKEN = new CityLocation(15, 10);

  private final PreviewedTown town = new PreviewedTown();

  private CityCheckpoint moment() {
    return town.getCity().getStorage().getCheckpoints().capture();
  }

  @Test
  void leavesTheCityAndItsFundsAsTheyWere() {
    CityCheckpoint before = moment();

    town.previewsAPoliceStation();

    // the seed is another one, because every checkpoint draws a new one
    assertThat(moment())
        .returns(before.values(), CityCheckpoint::values)
        .returns(before.state(), CityCheckpoint::state);
  }

  @Test
  void forecastsTheBuildingOfThePlayer() {
    town.previewsAPoliceStation();

    assertThat(town.getForecaster().getPlacements())
        .containsExactly(click(MicropolisTool.POLICE, FREE));
  }

  @Test
  void letsARoadBeBuiltAsUsual() {
    town.uses(MicropolisTool.ROADS, FREE);

    assertThat(town.events()).containsExactly("built with ROADS", "built");
  }

  @Test
  void letsEverythingBeBuiltWhileItIsOff() {
    town.setOn(false);

    town.previewsAPoliceStation();

    assertThat(town.events()).containsExactly("built with POLICE", "built");
  }

  @Test
  void forecastsNothingWhereThereIsNoRoom() {
    town.uses(MicropolisTool.POLICE, TAKEN);

    assertThat(town.getForecaster().getPlacements()).isEmpty();
  }

  @Test
  void refusesAPlaceWithoutRoomAsUsual() {
    town.uses(MicropolisTool.POLICE, TAKEN);

    assertThat(town.events()).containsExactly("BUILDING_IN_THE_WAY", "UHUH");
  }

  @Test
  void forecastsNothingThatTheCityCannotPay() {
    town.getCity().getBudget().setTotalFunds(0);

    town.previewsAPoliceStation();

    assertThat(town.getForecaster().getPlacements()).isEmpty();
  }
}
