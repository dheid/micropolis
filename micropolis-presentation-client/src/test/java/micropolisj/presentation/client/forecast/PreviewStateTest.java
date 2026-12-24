package micropolisj.presentation.client.forecast;

import static micropolisj.presentation.client.forecast.ForecastTown.click;
import static micropolisj.presentation.client.forecast.PreviewedTown.FREE;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** What the preview shows while a forecast runs, and when it gives one up. */
class PreviewStateTest {
  private static final Placement STATION = click(MicropolisTool.POLICE, FREE);

  private final PreviewedTown town = new PreviewedTown();

  @Test
  void runsUntilTheForecastIsThere() {
    town.previewsAPoliceStation();

    assertThat(town.getPreviews().getState()).isEqualTo(new RunningPreview(STATION));
  }

  @Test
  void showsWhatTheForecastFound() {
    town.previewsAPoliceStation().getForecaster().finish();

    assertThat(town.getPreviews().getState())
        .isEqualTo(new FinishedPreview(STATION, FakeForecaster.OUTCOME));
  }

  @Test
  void showsThatAForecastFailed() {
    town.previewsAPoliceStation().getForecaster().breakDown();

    assertThat(town.getPreviews().getState()).isEqualTo(new FailedPreview(STATION));
  }

  @Test
  void cancelsTheForecastWhenAnotherToolIsTakenUp() {
    town.previewsAPoliceStation().getTools().setTool(MicropolisTool.ROADS);

    assertThat(town.getForecaster().getAnswers())
        .extracting(CompletableFuture::isCancelled)
        .containsExactly(true);
  }

  @Test
  void cancelsTheForecastWhenANewOneStarts() {
    town.previewsAPoliceStation().previewsAPoliceStation();

    assertThat(town.getForecaster().getAnswers())
        .extracting(CompletableFuture::isCancelled)
        .containsExactly(true, false);
  }

  @Test
  void endsWhenItIsSwitchedOff() {
    town.previewsAPoliceStation().setOn(false);

    town.getPreviews().optionsChanged();

    assertThat(town.getPreviews().getState()).isEqualTo(new NoPreview());
  }

  @Test
  void staysWhenAnotherOptionChanges() {
    town.previewsAPoliceStation().getPreviews().optionsChanged();

    assertThat(town.getPreviews().getState()).isEqualTo(new RunningPreview(STATION));
  }

  @Test
  void ignoresAResultThatArrivesAfterThePreviewWasClosed() {
    Queue<Runnable> ui = new ArrayDeque<>();
    PreviewedTown late = new PreviewedTown(ui::add);
    late.previewsAPoliceStation().getForecaster().finish();
    late.getPreviews().dismiss();

    ui.forEach(Runnable::run);

    assertThat(late.getPreviews().getState()).isEqualTo(new NoPreview());
  }

  @Test
  void tellsItsListenersEachStep() {
    List<PreviewState> seen = new ArrayList<>();
    PreviewMode previews = town.getPreviews();
    previews.subscribe(() -> seen.add(previews.getState()));

    town.previewsAPoliceStation().getForecaster().finish();
    previews.dismiss();

    assertThat(seen)
        .containsExactly(
            new RunningPreview(STATION),
            new FinishedPreview(STATION, FakeForecaster.OUTCOME),
            new NoPreview());
  }
}
