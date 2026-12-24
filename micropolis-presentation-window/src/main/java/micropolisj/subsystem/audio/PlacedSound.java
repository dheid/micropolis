package micropolisj.subsystem.audio;

import java.io.IOException;
import java.net.URL;
import micropolisj.foundation.audio.SoundPlacement;
import micropolisj.subsystem.audio.sample.LowPass;
import micropolisj.subsystem.audio.sample.Mp3Effect;
import micropolisj.subsystem.audio.sample.WaveEffect;

/** A sound file as it is heard from its place. */
final class PlacedSound {
  private PlacedSound() {}

  /**
   * The samples of the WAV or MP3 file, as dull as its distance makes it.
   *
   * @throws IOException if the file cannot be read or decoded
   */
  static float[] decode(URL file, SoundPlacement placement) throws IOException {
    float[] samples =
        file.getPath().endsWith(".mp3") ? Mp3Effect.decode(file) : WaveEffect.decode(file);
    LowPass.dull(placement.highs(), samples);
    return samples;
  }
}
