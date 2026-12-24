package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URL;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import micropolisj.foundation.audio.SoundFamily;
import org.junit.jupiter.api.Test;

class SoundRepeatsTest {
  private static final NamedSound THREE = new NamedSound("test-three", SoundFamily.BUILDING);

  private final AtomicLong clock = new AtomicLong();
  private final SoundRepeats repeats =
      new SoundRepeats(
          new SoundPacing(clock::get), new SoundVariants(SoundSet::files, new Random(1)));

  private Optional<String> play(NamedSound sound) {
    return repeats.fileToPlay(sound, SoundSet.modern()).map(URL::toExternalForm);
  }

  private String playLater(NamedSound sound) {
    clock.addAndGet(sound.family().minimumDistance().toMillis());
    return play(sound).orElseThrow();
  }

  @Test
  void pacesTheVariantsOfASoundAsOne() {
    play(THREE);

    assertThat(play(THREE)).isEmpty();
  }

  @Test
  void givesNoVariantToASoundThatIsPacedAway() {
    // two variants take turns, so a turn lost to the paced request would repeat the first one
    NamedSound two = new NamedSound("test-two", SoundFamily.BUILDING);
    String first = play(two).orElseThrow();
    play(two);

    assertThat(playLater(two)).isNotEqualTo(first);
  }

  @Test
  void takesAnotherVariantForASample() {
    String first = play(THREE).orElseThrow();

    assertThat(repeats.sample(THREE, SoundSet.modern()).map(URL::toExternalForm))
        .isPresent()
        .get()
        .isNotEqualTo(first);
  }

  @Test
  void doesNotPaceASample() {
    repeats.sample(THREE, SoundSet.modern());

    assertThat(play(THREE)).isPresent();
  }

  @Test
  void hasNothingForASoundWithoutAFile() {
    assertThat(play(new NamedSound("test-missing", SoundFamily.BUILDING))).isEmpty();
  }
}
