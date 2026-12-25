package micropolisj.presentation.client.evaluation;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import org.jspecify.annotations.Nullable;

/** Runs a task after each evaluation of the city. */
@RequiredArgsConstructor
final class EvaluationListener implements CityListener {
  private final Runnable task;

  @Override
  public void evaluationChanged() {
    task.run();
  }

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    // only the evaluation is of interest
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    // only the evaluation is of interest
  }

  @Override
  public void fundsChanged() {
    // the funds are those of the evaluation
  }

  @Override
  public void optionsChanged() {
    // only the evaluation is of interest
  }
}
