package micropolisj.presentation.window;

import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.event.Sound;
import micropolisj.foundation.map.CityLocation;

final class SilentEffects implements ToolFeedback {
  @Override
  public boolean confirmDemolition() {
    return true;
  }

  @Override
  public void queried(int x, int y) {
    // nothing to do
  }

  @Override
  public void built() {
    // nothing to do
  }

  @Override
  public void message(MicropolisMessage message) {
    // nothing to do
  }

  @Override
  public void sound(Sound sound, CityLocation location) {
    // nothing to do
  }
}
