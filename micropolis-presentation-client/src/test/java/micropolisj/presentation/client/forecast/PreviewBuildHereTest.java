package micropolisj.presentation.client.forecast;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.Test;

/** Building what was previewed. */
class PreviewBuildHereTest {
  private final PreviewedTown town = new PreviewedTown();

  /** A preview that knows no city by itself, in a field, so that it lives as long as the test. */
  private final PreviewMode empty =
      new PreviewMode(() -> true, new ForecastTown()::moment, new FakeForecaster(), Runnable::run);

  @Test
  void buildsAsAnOrdinaryStroke() {
    town.previewsAPoliceStation().getPreviews().buildHere();

    assertThat(town.events()).containsExactly("built with POLICE", "built");
  }

  @Test
  void saysThatTheMoneyIsGone() {
    town.previewsAPoliceStation().getCity().getBudget().setTotalFunds(1);

    town.getPreviews().buildHere();

    assertThat(town.events()).containsExactly("INSUFFICIENT_FUNDS", "SORRY");
  }

  @Test
  void canBeTakenBack() {
    int before = town.getCity().getBudget().getTotalFunds();
    town.previewsAPoliceStation().getPreviews().buildHere();

    town.getOutcome().undo();

    assertThat(town)
        .returns(before, played -> played.getCity().getBudget().getTotalFunds())
        .returns(3, played -> played.events().size());
  }

  @Test
  void endsThePreview() {
    town.previewsAPoliceStation().getPreviews().buildHere();

    assertThat(town.getPreviews().getState()).isEqualTo(new NoPreview());
  }

  @Test
  void buildsNothingWithoutAPreview() {
    town.previewsAPoliceStation().getPreviews().dismiss();

    town.getPreviews().buildHere();

    assertThat(town.events()).isEmpty();
  }

  @Test
  void letsGoOfTheCityOnceItIsClosed() {
    ReleaseProbe city = previewed(empty);

    empty.dismiss();

    assertThat(city.isReleased()).isTrue();
  }

  private static ReleaseProbe previewed(PreviewMode previews) {
    City city = new ForecastTown().getCity();
    previews.takes(
        ForecastTown.click(MicropolisTool.POLICE, PreviewedTown.FREE)
            .strokeOn(city.getToolTarget()));
    // the stroke holds the parts of the city, not the city itself
    return new ReleaseProbe(city.getCityMap());
  }
}
