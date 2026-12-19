package micropolisj.gameplay;

import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.view.MapListener;
import micropolisj.foundation.view.SpriteView;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import org.jspecify.annotations.Nullable;

@SuppressWarnings("PMD.TooManyMethods") // one method per event of both listeners
@Getter(AccessLevel.PACKAGE)
final class RecordingListener implements MapListener, CityListener {
  private final List<String> events = new ArrayList<>();

  @Override
  public void mapOverlayDataChanged() {
    events.add("overlay");
  }

  @Override
  public void spriteMoved(SpriteView sprite) {
    events.add("sprite");
  }

  @Override
  public void tileChanged(int xpos, int ypos) {
    events.add("tile");
  }

  @Override
  public void tilesAnimated() {
    events.add("animation");
  }

  @Override
  public void wholeMapChanged() {
    events.add("map");
  }

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    events.add("message");
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    events.add("sound");
  }

  @Override
  public void optionsChanged() {
    events.add("options");
  }

  @Override
  public void demandChanged() {
    events.add("demand");
  }

  @Override
  public void evaluationChanged() {
    events.add("evaluation");
  }

  @Override
  public void censusChanged() {
    events.add("census");
  }

  @Override
  public void fundsChanged() {
    events.add("funds");
  }
}
