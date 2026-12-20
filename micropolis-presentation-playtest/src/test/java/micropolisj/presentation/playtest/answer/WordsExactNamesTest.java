package micropolisj.presentation.playtest.answer;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** The names of the buildings only the modern mode tells apart. */
class WordsExactNamesTest {
  @Test
  void namesThemByWords() {
    assertThat(IntStream.rangeClosed(28, 31).mapToObj(Words::building))
        .containsExactly("HOSPITAL", "CHURCH", "PARK", "COAL_SMOKE");
  }
}
