package micropolisj.presentation.client.audio;

import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.audio.SoundOutput;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.Sound;

/** Chooses which of the sounds of the city the player gets to hear. */
@RequiredArgsConstructor
public final class CitySounds {
  private final SoundOutput output;
  private final BooleanSupplier enabled;
  private final Predicate<CityLocation> onScreen;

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

  /** Silences the sounds that are playing. */
  public void stopAll() {
    output.stopAll();
  }
}
