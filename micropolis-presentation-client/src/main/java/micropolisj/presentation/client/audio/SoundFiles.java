package micropolisj.presentation.client.audio;

import static com.google.common.base.Preconditions.checkNotNull;

import java.net.URL;
import java.util.Map;
import java.util.Optional;
import micropolisj.gameplay.event.Sound;

/** The audio files that play the sounds of the city. */
final class SoundFiles {
  /** Sounds without an entry are silent. */
  private static final Map<Sound, String> NAMES =
      Map.ofEntries(
          Map.entry(Sound.EXPLOSION_LOW, "explosion-low"),
          Map.entry(Sound.EXPLOSION_HIGH, "explosion-high"),
          Map.entry(Sound.EXPLOSION_BOTH, "explosion-low"),
          Map.entry(Sound.UHUH, "bop"),
          Map.entry(Sound.SORRY, "bop"),
          Map.entry(Sound.BUILD, "layzone"),
          Map.entry(Sound.HONKHONK_LOW, "honkhonk-low"),
          Map.entry(Sound.HONKHONK_MED, "honkhonk-med"),
          Map.entry(Sound.HONKHONK_HIGH, "honkhonk-high"),
          Map.entry(Sound.HONKHONK_HI, "honkhonk-hi"),
          Map.entry(Sound.SIREN, "siren"),
          Map.entry(Sound.HEAVYTRAFFIC, "heavytraffic"),
          Map.entry(Sound.MONSTER, "zombie-roar-5"));

  private SoundFiles() {}

  /** The file of the sound, or empty if the sound is silent. */
  static Optional<URL> find(Sound sound) {
    return Optional.ofNullable(NAMES.get(sound))
        .map(name -> {
          String resource = "/sounds/" + name + ".wav";
          return checkNotNull(SoundFiles.class.getResource(resource), resource);
        });
  }
}
