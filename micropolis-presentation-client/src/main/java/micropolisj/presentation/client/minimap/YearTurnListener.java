package micropolisj.presentation.client.minimap;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import org.jspecify.annotations.Nullable;

/**
 * Runs an action whenever the city was evaluated, which it is once a year, and after loading or a
 * jump in time.
 */
@RequiredArgsConstructor
final class YearTurnListener implements CityListener {
  private final Runnable onEvaluation;

  @Override
  public void evaluationChanged() {
    onEvaluation.run();
  }

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    // nothing to do
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    // nothing to do
  }

  @Override
  public void fundsChanged() {
    // nothing to do
  }

  @Override
  public void optionsChanged() {
    // nothing to do
  }
}
