package micropolisj.presentation.client.scenario;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.scenario.CityStanding;
import org.junit.jupiter.api.Test;

/** When a view of the scenario card has to read it again. */
class ScenarioCardListenerTest {
  private final HeldListeners events = new HeldListeners();
  private final ScenarioCardModel model =
      new ScenarioCardModel(Optional::empty, () -> new CityStanding(0, 500, 0, 0), () -> 0, events);
  private final AtomicInteger calls = new AtomicInteger();

  @Test
  void tellsAboutACensus() {
    model.subscribe(calls::incrementAndGet);
    events.all().forEach(CityListener::censusChanged);

    assertThat(calls).hasValue(1);
  }

  @Test
  void tellsAboutALoadedCity() {
    model.subscribe(calls::incrementAndGet);
    events.all().forEach(CityListener::evaluationChanged);

    assertThat(calls).hasValue(1);
  }

  @Test
  void tellsAboutTheVerdict() {
    model.subscribe(calls::incrementAndGet);
    events.all().forEach(listener -> listener.cityMessage(MicropolisMessage.SCENARIO_WON, null));

    assertThat(calls).hasValue(1);
  }

  @Test
  void fallsSilentAfterTheUndo() {
    model.subscribe(calls::incrementAndGet).run();
    events.all().forEach(CityListener::censusChanged);

    assertThat(calls).hasValue(0);
  }
}
