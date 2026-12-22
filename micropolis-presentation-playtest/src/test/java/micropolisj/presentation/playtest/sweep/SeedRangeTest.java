package micropolisj.presentation.playtest.sweep;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SeedRangeTest {

  @Test
  void includesBothEnds() throws CommandException {
    assertThat(SeedRange.parse("3-5")).isEqualTo(new SeedRange(3, 5));
  }

  @Test
  void takesAThousandSeeds() throws CommandException {
    assertThat(SeedRange.parse("1-1000")).isEqualTo(new SeedRange(1, 1000));
  }

  @Test
  void rejectsMoreThanAThousandSeeds() {
    assertThatThrownBy(() -> SeedRange.parse("1-1001"))
        .isInstanceOf(CommandException.class)
        .hasMessageContaining("at most 1000 seeds");
  }

  @Test
  void rejectsARangeThatEndsBeforeItStarts() {
    assertThatThrownBy(() -> SeedRange.parse("5-1"))
        .isInstanceOf(CommandException.class)
        .hasMessageContaining("ends before it starts");
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "3", "a-b", "-1-3", "1-99999999999999999999"})
  void rejectsWhatIsNoRange(String text) {
    assertThatThrownBy(() -> SeedRange.parse(text))
        .isInstanceOf(CommandException.class)
        .hasMessageContaining("--seeds takes");
  }
}
