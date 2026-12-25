package micropolisj.presentation.client.menu;

import static java.util.concurrent.CompletableFuture.completedStage;

import java.util.Optional;
import micropolisj.presentation.client.history.PlayedHistory;
import micropolisj.presentation.client.history.TimeTravelRestore;
import micropolisj.presentation.client.persistence.CityHost;
import micropolisj.presentation.client.persistence.SimulationPause;
import micropolisj.presentation.client.persistence.TimelineStore;
import micropolisj.presentation.client.persistence.UnsavedChanges;

/** The timeline of the city for the menu tests, in which nothing is chosen. */
final class TimelineFixtures {
  private TimelineFixtures() {}

  static TimelineStore store(CityHost host) {
    return new PlayedHistory(host::city, () -> true, move -> {});
  }

  static TimeTravelRestore restore(
      CityHost host, SimulationPause simulation, UnsavedChanges changes) {
    return new TimeTravelRestore(
        new PlayedHistory(host::city, () -> true, move -> {}),
        host,
        view -> completedStage(Optional.empty()),
        new AlwaysConfirmed(),
        simulation,
        changes);
  }
}
