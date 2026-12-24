package micropolisj.presentation.client.audio;

import java.net.URL;
import java.util.Map;
import java.util.Optional;
import micropolisj.foundation.audio.SoundFamily;
import micropolisj.gameplay.event.Sound;

/** The audio files that play the sounds of the city. */
final class SoundFiles {
  /** Sounds without an entry are silent. */
  private static final Map<Sound, NamedSound> NAMES =
      Map.ofEntries(
          Map.entry(Sound.EXPLOSION_LOW, new NamedSound("explosion-low", SoundFamily.DISASTER)),
          Map.entry(Sound.EXPLOSION_HIGH, new NamedSound("explosion-high", SoundFamily.DISASTER)),
          Map.entry(Sound.EXPLOSION_BOTH, new NamedSound("explosion-low", SoundFamily.DISASTER)),
          Map.entry(Sound.UHUH, new NamedSound("bop", SoundFamily.INTERFACE)),
          Map.entry(Sound.SORRY, new NamedSound("bop", SoundFamily.INTERFACE)),
          Map.entry(Sound.BUILD, new NamedSound("layzone", SoundFamily.BUILDING)),
          Map.entry(Sound.HONKHONK_LOW, new NamedSound("honkhonk-low", SoundFamily.AMBIENCE)),
          Map.entry(Sound.HONKHONK_MED, new NamedSound("honkhonk-med", SoundFamily.AMBIENCE)),
          Map.entry(Sound.HONKHONK_HIGH, new NamedSound("honkhonk-high", SoundFamily.AMBIENCE)),
          Map.entry(Sound.HONKHONK_HI, new NamedSound("honkhonk-hi", SoundFamily.AMBIENCE)),
          Map.entry(Sound.SIREN, new NamedSound("siren", SoundFamily.WARNING)),
          Map.entry(Sound.HEAVYTRAFFIC, new NamedSound("heavytraffic", SoundFamily.NEWS)),
          Map.entry(Sound.MONSTER, new NamedSound("zombie-roar-5", SoundFamily.DISASTER)));

  private SoundFiles() {}

  /** The sound that plays for what the city reports, or empty if that is silent. */
  static Optional<NamedSound> named(Sound sound) {
    return Optional.ofNullable(NAMES.get(sound));
  }

  /** The file of the sound, or empty if the sound is silent. */
  static Optional<URL> find(Sound sound, SoundSet set) {
    return named(sound).flatMap(named -> set.find(named.name()));
  }
}
