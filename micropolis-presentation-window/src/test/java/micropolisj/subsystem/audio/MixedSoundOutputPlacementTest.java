package micropolisj.subsystem.audio;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.audio.SoundCue;
import micropolisj.foundation.audio.SoundFamily;
import micropolisj.foundation.audio.SoundPlacement;
import org.junit.jupiter.api.Test;

/** What reaches the device of a sound that has a place. */
class MixedSoundOutputPlacementTest {
  private final List<float[]> blocks = new ArrayList<>();
  private int opened;

  private final MixedSoundOutput output =
      new MixedSoundOutput(Runnable::run, this::open, Runnable::run);

  private MusicLine open() {
    opened++;
    return new MusicLine() {
      @Override
      public void write(float... samples) {
        blocks.add(samples.clone());
      }

      @Override
      public void halt() {
        // nothing rests in memory
      }

      @Override
      public void close() {
        // nothing to give back
      }
    };
  }

  private void play(SoundPlacement placement) {
    URL file = checkNotNull(MixedSoundOutputPlacementTest.class.getResource("/sounds/bop.wav"));
    output.play(new SoundCue(file, SoundFamily.BUILDING, 0.5f, placement));
  }

  /** The energy of the channel, 0 for the left and 1 for the right one. */
  private double energy(int channel) {
    double sum = 0;
    for (float[] block : blocks) {
      for (int i = channel; i < block.length; i += 2) {
        sum += block[i] * block[i];
      }
    }
    return sum;
  }

  /** How much the left channel changes from frame to frame, which the high frequencies do. */
  private double roughness() {
    double sum = 0;
    for (float[] block : blocks) {
      for (int i = 2; i < block.length; i += 2) {
        sum += Math.abs(block[i] - block[i - 2]);
      }
    }
    return sum;
  }

  @Test
  void pansTheSound() {
    play(new SoundPlacement(0.7f, 1, 1));

    assertThat(energy(1)).isGreaterThan(4 * energy(0));
  }

  @Test
  void multipliesTheLevelOfThePlaceWithTheOneOfThePlayer() {
    play(SoundPlacement.CENTRED);
    double near = energy(0);
    blocks.clear();
    play(new SoundPlacement(0, 0.5f, 1));

    assertThat(energy(0) / near).isBetween(0.24, 0.26);
  }

  @Test
  void dullsADistantSound() {
    play(SoundPlacement.CENTRED);
    double near = roughness();
    blocks.clear();
    play(new SoundPlacement(0, 1, 0));

    assertThat(roughness()).isLessThan(0.95 * near);
  }

  @Test
  void opensNoDeviceForASoundOutOfEarshot() {
    play(new SoundPlacement(0, 0, 0));

    assertThat(opened).isZero();
  }
}
