package micropolisj.presentation.client.score.sector;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import org.jspecify.annotations.Nullable;

/** Has the watch look at the years whenever the city may have closed one or changed its mode. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class YearListener implements CityListener {

  private final Runnable look;

  // a year closes right after the evaluation, so the next census or demand shows it at the latest
  @Override
  public void evaluationChanged() {
    look.run();
  }

  @Override
  public void censusChanged() {
    look.run();
  }

  @Override
  public void demandChanged() {
    look.run();
  }

  // the mode decides whether anything is shown
  @Override
  public void optionsChanged() {
    look.run();
  }

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    // no message changes a year
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    // no sound changes a year
  }

  @Override
  public void fundsChanged() {
    // money is no result
  }
}
