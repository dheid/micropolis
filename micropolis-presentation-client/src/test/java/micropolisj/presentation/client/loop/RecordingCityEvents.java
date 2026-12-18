package micropolisj.presentation.client.loop;

import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.EarthquakeListener;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import org.jspecify.annotations.Nullable;

/** Writes down which events of a city it heard. */
final class RecordingCityEvents implements CityListener, EarthquakeListener {
  @Getter(AccessLevel.PACKAGE)
  private final List<String> heard = new ArrayList<>();

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    heard.add("message");
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    heard.add("sound");
  }

  @Override
  public void fundsChanged() {
    heard.add("funds");
  }

  @Override
  public void optionsChanged() {
    heard.add("options");
  }

  @Override
  public void earthquakeStarted() {
    heard.add("earthquake");
  }
}
