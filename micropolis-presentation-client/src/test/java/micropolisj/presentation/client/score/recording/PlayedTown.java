package micropolisj.presentation.client.score.recording;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.budget.BudgetForm;
import micropolisj.presentation.client.forecast.PreviewMode;
import micropolisj.presentation.client.history.PlayedHistory;
import micropolisj.presentation.client.secret.SecretFinder;

/** A recorded town with the timeline, the budget window, the key word and the previews. */
@Getter(AccessLevel.PACKAGE)
final class PlayedTown {
  private final RecordedTown town = new RecordedTown().followed();
  private final City city = town.getCity();
  private final AtomicBoolean timelineOn = new AtomicBoolean(true);
  private final PlayedHistory history =
      new PlayedHistory(town::getCity, timelineOn::get, town.getRecorder()::note);
  private final SecretFinder secrets =
      new SecretFinder(
          secret -> {}, town.getRecorder().notingKeyword(() -> city.getFundCheat().run()));
  private final PreviewMode previews =
      new PreviewMode(
          () -> true,
          city.getStorage().getCheckpoints()::captureForCopy,
          (checkpoint, placement, weeks) -> new CompletableFuture<>(),
          Runnable::run);

  PlayedTown() {
    city.getCityEvents().subscribe(new DisasterKeeper(history));
  }

  /** The budget window as it is opened now. */
  BudgetForm openBudget() {
    return BudgetForm.from(
        town.getRecorder().noting(city.getBudget()), city.getBudgetNumbers(), city.getSettings());
  }

  /** Runs the city, keeping its years, as the simulation of the game does. */
  void run(int frames) {
    for (int i = 0; i < frames; i++) {
      town.run(1);
      history.stepped();
    }
  }

  void typeKeyword() {
    "fund".chars().forEach(typed -> secrets.typed((char) typed));
  }

  /** Looks at where a building would go. */
  void preview(int x, int y) {
    previews.takes(town.stroke(MicropolisTool.POLICE, x, y, x, y));
    previews.dismiss();
  }
}
