package micropolisj.gameplay.persistence;

import static micropolisj.gameplay.persistence.RunSectionBytes.HEAD_LENGTH;
import static micropolisj.gameplay.persistence.RunSectionBytes.plainRun;
import static micropolisj.gameplay.persistence.RunSectionBytes.read;
import static micropolisj.gameplay.persistence.RunSectionBytes.run;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.util.List;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.run.RunYear;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Numbers of a run that no game writes are brought into range. */
class RunSectionLimitsTest {

  @TempDir private Path dir;

  @Test
  void clampsANegativeStartWeekAndLevel() throws IOException {
    assertThat(read(dir, run(1, 0, -7, -3, 0, 0, 0))).isEqualTo(plainRun(0, 0, List.of()));
  }

  @Test
  void clampsALevelThatIsTooHigh() throws IOException {
    assertThat(read(dir, run(1, 0, 0, 9, 0, 0, 0))).isEqualTo(plainRun(0, 2, List.of()));
  }

  @Test
  void clampsTheNumbersOfAYear() throws IOException {
    byte[] bytes = run(1, 0, 0, 0, 0, 2, 2);
    ByteBuffer content = ByteBuffer.wrap(bytes);
    content.putInt(HEAD_LENGTH, -5).putInt(HEAD_LENGTH + 4, -6);
    content.putInt(HEAD_LENGTH + 8, 7).putInt(HEAD_LENGTH + 12, 5000);

    assertThat(read(dir, bytes))
        .isEqualTo(plainRun(0, 0, List.of(new RunYear(0, 0), new RunYear(7, 1000))));
  }

  @Test
  void keepsNoMoreThanACenturyOfYears() throws IOException {
    RunState read = read(dir, run(1, 0, 0, 0, 0, 150, 150));

    assertThat(read).extracting(state -> state.years().size()).isEqualTo(RunState.MAX_YEARS);
  }

  @Test
  void readsNoYearForANegativeNumberOfYears() throws IOException {
    assertThat(read(dir, run(1, 0, 0, 0, 0, -1, 0))).isEqualTo(plainRun(0, 0, List.of()));
  }
}
