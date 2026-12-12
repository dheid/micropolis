package micropolisj.gui.audio;

import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import micropolisj.engine.event.Sound;
import micropolisj.engine.map.CityLocation;

/** Chooses which of the sounds of the city the player gets to hear. */
public final class CitySounds {
  private final SoundOutput output;
  private final BooleanSupplier enabled;
  private final Predicate<CityLocation> onScreen;

  public CitySounds(SoundOutput output, BooleanSupplier enabled, Predicate<CityLocation> onScreen) {
    this.output = output;
    this.enabled = enabled;
    this.onScreen = onScreen;
  }

  public void play(Sound sound, CityLocation location) {
    if (!enabled.getAsBoolean()) {
      return;
    }
    // the fog horn of ships would be annoying if it came from everywhere
    if (sound == Sound.HONKHONK_LOW && !onScreen.test(location)) {
      return;
    }
    SoundFiles.find(sound).ifPresent(output::play);
  }
}
