package micropolisj.presentation.client.goal;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import org.jspecify.annotations.Nullable;

/** Reports what in a city may change the shown goals besides a choice of the player. */
@RequiredArgsConstructor
final class GoalListener implements CityListener {
  private final Runnable changed;

  /** The verdict of a scenario is a message, and it gives the city back to free play. */
  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    changed.run();
  }

  /** A loaded city reports its evaluation too. */
  @Override
  public void evaluationChanged() {
    changed.run();
  }

  /** The mode of the city is one of its options. */
  @Override
  public void optionsChanged() {
    changed.run();
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    // no sound changes a goal
  }

  @Override
  public void fundsChanged() {
    // the funds count at the yearly evaluation only
  }
}
