package micropolisj.presentation.client.forecast;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.concurrent.Future;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.tool.ToolStroke;
import micropolisj.presentation.client.tool.StrokePreview;
import micropolisj.presentation.client.tool.ToolController;
import micropolisj.presentation.client.tool.ToolOutcome;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Forecasts the next building instead of building it, and builds it once the player has seen what
 * it would change. A forecast runs beside the simulation; it is given up as soon as another one
 * starts, the player takes up another tool, the option is switched off or the city is replaced.
 * Call it on the UI thread only, like the views that listen to it.
 */
@RequiredArgsConstructor
public final class PreviewMode implements StrokePreview {
  private static final Logger LOG = LoggerFactory.getLogger(PreviewMode.class);

  /** One year, after which most effects of a building show. */
  private static final int FORECAST_WEEKS = 48;

  /** Whether the player wants previews and the city offers them. */
  private final BooleanSupplier on;

  /** The state of the city now; only asked on the UI thread, which alone changes the city. */
  private final Supplier<CityCheckpoint> moment;

  private final Forecaster forecaster;

  /** Runs what a finished forecast changes here on the UI thread. */
  private final Executor ui;

  private final List<Runnable> listeners = new ArrayList<>();

  /** Applies a stroke as if there was no preview; there is none to apply before it is connected. */
  private Consumer<ToolStroke> builder = unconnected -> {};

  @Getter private PreviewState state = new NoPreview();

  /** Builds the previewed stroke; keeps its city in memory until the preview ends. */
  private @Nullable Runnable remembered;

  /** The forecast asked for last; cancelling one that is done changes nothing. */
  private Future<ForecastOutcome> running = new CompletableFuture<>();

  /** Counts the forecasts asked for and given up, so that a late answer is recognized. */
  private int asking;

  /** Previews the strokes of {@code tools} and has {@code outcome} build what the player keeps. */
  public void connect(ToolController tools, ToolOutcome outcome) {
    builder = outcome::apply;
    tools.setPreviews(this);
  }

  /**
   * Starts to forecast the stroke if it is a building that could be built now; anything else is
   * left to the ordinary way, which also tells the player why a place is refused.
   */
  @Override
  public boolean takes(ToolStroke stroke) {
    if (!on.getAsBoolean() || !PreviewedTools.covers(stroke.getTool()) || !stroke.isApplicable()) {
      return false;
    }
    cancelRunning();
    Placement placement = Placement.from(stroke);
    remembered = () -> builder.accept(stroke);
    show(new RunningPreview(placement));
    CompletableFuture<ForecastOutcome> forecast =
        forecaster.forecast(moment.get(), placement, FORECAST_WEEKS);
    running = forecast;
    int asked = asking;
    CompletionStage<ForecastOutcome> answer = forecast;
    answer.whenComplete((outcome, failure) ->
        ui.execute(() -> {
          // an answer that was given up may still have been on its way to this thread
          if (asked == asking) {
            show(stateAfter(placement, outcome, failure));
          }
        }));
    return true;
  }

  /** Ends the preview, whose tool is no longer in hand. */
  @Override
  public void toolChanged() {
    dismiss();
  }

  /** Ends the preview if the player or the mode of the city has switched previews off. */
  public void optionsChanged() {
    if (!on.getAsBoolean()) {
      dismiss();
    }
  }

  /**
   * Builds what is previewed, if anything, as an ordinary stroke: with the funds, the land and the
   * messages of this moment, while the forecast still runs too. The preview ends either way.
   */
  public void buildHere() {
    Runnable build = remembered;
    dismiss();
    if (build != null) {
      build.run();
    }
  }

  /** Ends the preview without building and lets go of its city. */
  public void dismiss() {
    cancelRunning();
    if (remembered != null) {
      remembered = null;
      show(new NoPreview());
    }
  }

  /** Has {@code listener} called whenever the state changes; returns the undo. */
  public Runnable subscribe(Runnable listener) {
    listeners.add(listener);
    return () -> listeners.remove(listener);
  }

  private void cancelRunning() {
    asking++;
    running.cancel(/* mayInterruptIfRunning= */ false);
  }

  private void show(PreviewState next) {
    state = next;
    List.copyOf(listeners).forEach(Runnable::run);
  }

  private static PreviewState stateAfter(
      Placement placement, @Nullable ForecastOutcome outcome, @Nullable Throwable failure) {
    if (outcome == null) {
      LOG.error("Cannot forecast {}", placement, failure);
      return new FailedPreview(placement);
    }
    return new FinishedPreview(placement, outcome);
  }
}
