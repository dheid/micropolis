package micropolisj.presentation.playtest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.sweep.SeedRange;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class PlaytestSweepOptionsTest {

  @Test
  void takesTheSeedsToSweep() throws CommandException {
    assertThat(PlaytestOptions.parse("--seeds", "1-3").getSeeds()).isEqualTo(new SeedRange(1, 3));
  }

  @ParameterizedTest
  @CsvSource({
    "5-1, ends before it starts",
    "1-1001, at most 1000 seeds",
  })
  void rejectsSeedsItCannotPlay(String seeds, String why) {
    assertThatThrownBy(() -> PlaytestOptions.parse("--seeds", seeds))
        .isInstanceOf(CommandException.class)
        .hasMessageContaining(why);
  }

  @ParameterizedTest
  @ValueSource(strings = {"--summary", "--compare=second.jsonl"})
  void rejectsASummaryOrComparisonWithoutSeeds(String option) {
    assertThatThrownBy(() -> PlaytestOptions.parse(option))
        .isInstanceOf(CommandException.class)
        .hasMessage("--summary and --compare need --seeds");
  }

  @ParameterizedTest
  @CsvSource({"--report", "--replay"})
  void rejectsAFolderForASweep(String option) {
    assertThatThrownBy(() -> PlaytestOptions.parse("--seeds", "1-2", option, "folder"))
        .isInstanceOf(CommandException.class)
        .hasMessageContaining("--seeds cannot be combined with --report or --replay");
  }
}
