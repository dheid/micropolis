package micropolisj.presentation.client.scenario;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import org.jspecify.annotations.Nullable;

/** Reports what in a city may change the card of the scenario. */
@RequiredArgsConstructor
final class ScenarioCardListener implements CityListener {
  private final Runnable changed;

  /** The verdict of the scenario is a message, and it takes the card away. */
  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    changed.run();
  }

  /** The numbers move with the census. */
  @Override
  public void censusChanged() {
    changed.run();
  }

  /** A loaded city reports its evaluation too. */
  @Override
  public void evaluationChanged() {
    changed.run();
  }

  /** Whether the card shows at all depends on the mode of the city. */
  @Override
  public void optionsChanged() {
    changed.run();
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    // no sound changes the card
  }

  @Override
  public void fundsChanged() {
    // no goal of a scenario asks for money
  }
}
