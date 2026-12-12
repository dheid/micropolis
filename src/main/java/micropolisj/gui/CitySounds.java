package micropolisj.gui;

import java.net.URL;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import micropolisj.engine.CityLocation;
import micropolisj.engine.Sound;

/** Chooses which of the sounds of the city the player gets to hear. */
final class CitySounds {
  private final SoundOutput output;
  private final BooleanSupplier enabled;
  private final Predicate<CityLocation> onScreen;

  CitySounds(SoundOutput output, BooleanSupplier enabled, Predicate<CityLocation> onScreen) {
    this.output = output;
    this.enabled = enabled;
    this.onScreen = onScreen;
  }

  void play(Sound sound, CityLocation location) {
    if (!enabled.getAsBoolean()) {
      return;
    }
    // the fog horn of ships would be annoying if it came from everywhere
    if (sound == Sound.HONKHONK_LOW && !onScreen.test(location)) {
      return;
    }
    URL audioFile = sound.getAudioFile();
    if (audioFile != null) {
      output.play(audioFile);
    }
  }
}
