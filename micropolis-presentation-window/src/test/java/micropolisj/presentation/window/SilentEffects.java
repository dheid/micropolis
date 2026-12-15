package micropolisj.presentation.window;

import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.presentation.client.tool.ToolFeedback;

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
