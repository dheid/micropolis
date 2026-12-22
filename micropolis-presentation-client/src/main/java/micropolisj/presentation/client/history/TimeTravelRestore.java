package micropolisj.presentation.client.history;

import static java.util.concurrent.CompletableFuture.completedStage;

import java.util.concurrent.CompletionStage;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.Speed;
import micropolisj.presentation.client.maplook.ShownMode;
import micropolisj.presentation.client.persistence.CityHost;
import micropolisj.presentation.client.persistence.SimulationPause;
import micropolisj.presentation.client.persistence.UnsavedChanges;
import micropolisj.presentation.client.prompt.DestructionPrompts;

/** The way back to an earlier moment of the city, chosen from its timeline. */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class TimeTravelRestore {

  private final PlayedHistory history;
  private final CityHost game;
  private final TimeTravelChooser chooser;
  private final DestructionPrompts confirmations;
  private final SimulationPause simulation;
  private final UnsavedChanges changes;

  /**
   * Lets the player choose a moment and takes the city back to it.
   *
   * @return whether the city went back
   */
  public CompletionStage<Boolean> choose() {
    TimeTravel travel = history.travel();
    if (travel.getTimeline().isEmpty()) {
      return completedStage(false);
    }
    return simulation.pausedUntil(() -> offered(travel));
  }

  private CompletionStage<Boolean> offered(TimeTravel travel) {
    TimeTravelView view = viewOf(travel.getTimeline());
    return chooser
        .choose(view)
        .thenCompose(chosen ->
            chosen
                .map(choice -> answered(travel, view.entries().get(choice.place()), choice))
                .orElseGet(() -> completedStage(false)));
  }

  private CompletionStage<Boolean> answered(
      TimeTravel travel, TimeTravelEntry entry, TimeTravelChoice choice) {
    return choice.discards() ? discarded(travel, entry) : confirmed(travel, entry);
  }

  /** The list is shown again afterwards, because the player has not gone anywhere yet. */
  private CompletionStage<Boolean> discarded(TimeTravel travel, TimeTravelEntry entry) {
    return confirmations
        .confirmDiscardTimeline(entry.branchName())
        .thenCompose(confirmed -> {
          if (confirmed) {
            travel.getTimeline().discard(entry.branch());
            changes.playerActed();
          }
          return offered(travel);
        });
  }

  private TimeTravelView viewOf(CityTimeline timeline) {
    City city = game.city();
    return TimeTravelView.showing(
        timeline,
        MomentFacts.reading(
            city.getSimulation().time().getCityTime(),
            city.getPopulation().getAsInt(),
            city.getBudget().getTotalFunds()),
        ShownMode.graphicsOf(city.getSettings().getOptions()));
  }

  private CompletionStage<Boolean> confirmed(TimeTravel travel, TimeTravelEntry entry) {
    return confirmations
        .confirmTimeTravel()
        .thenApply(confirmed -> {
          if (confirmed) {
            // the pace is the mayor's choice now, not that of the moment returned to
            Speed speed = game.city().getSettings().getOptions().simSpeed();
            travel.travelTo(entry.branch(), entry.moment());
            game.city().getSettings().setSpeed(speed);
            // the views are built anew, because not every restored value has an event
            game.play(game.city());
            changes.playerActed();
          }
          return confirmed;
        });
  }
}
