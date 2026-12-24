package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicLong;
import micropolisj.foundation.audio.SoundFamily;
import org.junit.jupiter.api.Test;

class SoundPacingTest {
  private static final NamedSound LAYZONE = new NamedSound("layzone", SoundFamily.BUILDING);

  private final AtomicLong clock = new AtomicLong();
  private final SoundPacing pacing = new SoundPacing(clock::get);

  private boolean askedAfter(long milliseconds, NamedSound sound) {
    pacing.letsThrough(LAYZONE);
    clock.addAndGet(milliseconds);
    return pacing.letsThrough(sound);
  }

  @Test
  void dropsTheSameSoundWithinItsDistance() {
    assertThat(askedAfter(59, LAYZONE)).isFalse();
  }

  @Test
  void letsTheSameSoundThroughAfterItsDistance() {
    assertThat(askedAfter(60, LAYZONE)).isTrue();
  }

  @Test
  void letsAnotherSoundThroughAtOnce() {
    assertThat(askedAfter(0, new NamedSound("siren", SoundFamily.WARNING))).isTrue();
  }

  @Test
  void countsTheDistanceFromTheLastSoundThatWasPlayed() {
    askedAfter(40, LAYZONE);
    clock.addAndGet(20);

    assertThat(pacing.letsThrough(LAYZONE)).isTrue();
  }
}
