package micropolisj.gameplay.persistence;

import static micropolisj.gameplay.persistence.SectionedCity.HEIGHT;
import static micropolisj.gameplay.persistence.SectionedCity.WIDTH;
import static micropolisj.gameplay.persistence.SectionedCity.section;
import static micropolisj.gameplay.persistence.SectionedCity.sectioned;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import micropolisj.gameplay.goal.CityGoal;
import micropolisj.gameplay.goal.GoalProgress;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** The section of a city file that keeps the goals the player chose. */
class GoalSectionTest {

  private static final String TAG = "GOAL";
  private static final GoalProgress BIG = GoalProgress.begin(CityGoal.BIG_CITY);

  @TempDir private Path dir;

  private List<GoalProgress> read(byte[] content) throws IOException {
    Path file = Files.write(dir.resolve("city.cty"), content);
    return CityFile.read(file, new char[HEIGHT][WIDTH], new History()).goals();
  }

  private static byte[] save(CityRecord city) {
    return CityFile.toBytes(city, new History(), new char[HEIGHT][WIDTH], (x, y) -> false);
  }

  private static byte[] goalSection(int... values) throws IOException {
    ByteBuffer content = ByteBuffer.allocate(values.length * Integer.BYTES);
    content.asIntBuffer().put(values);
    return sectioned(1, section(TAG, content.capacity(), content.array()));
  }

  @Test
  void readsBackTheGoalsItWrites() throws IOException {
    List<GoalProgress> goals =
        List.of(
            new GoalProgress(
                CityGoal.BALANCED_BUDGET, 3, /* reached= */ false, 5_000, /* fallen= */ false),
            new GoalProgress(
                CityGoal.RECOVERY, 1, /* reached= */ true, 10_000, /* fallen= */ true));

    assertThat(read(save(ExampleCity.VALUES.withGoals(goals)))).isEqualTo(goals);
  }

  @Test
  void writesNoSectionForACityWithoutGoals() {
    assertThat(new String(save(ExampleCity.VALUES), StandardCharsets.ISO_8859_1))
        .doesNotContain(TAG);
  }

  @Test
  void aFileWithoutTheSectionHasNoGoals() throws IOException {
    assertThat(read(sectioned(1, new byte[0]))).isEmpty();
  }

  @Test
  void dropsUnknownGoalsAndGoalsListedAgain() throws IOException {
    assertThat(read(goalSection(1, 99, 0, 0, 0, 0, 2, 0, 0, 0, 0, 2, 0, 1, 0, 0)))
        .containsExactly(BIG);
  }

  @Test
  void limitsImpossibleNumbers() throws IOException {
    assertThat(read(goalSection(1, 2, -7, 0, -7, 0))).containsExactly(BIG);
  }

  @Test
  void ignoresTheGoalsOfANewerVersion() throws IOException {
    assertThat(read(goalSection(2, 2, 0, 0))).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 3, 8, 28})
  void rejectsASectionThatIsCutOff(int length) throws IOException {
    byte[] version = {0, 0, 0, 1};
    byte[] content = Arrays.copyOf(version, length);
    byte[] file = sectioned(1, section(TAG, length, content));

    assertThatThrownBy(() -> read(file)).isInstanceOf(CityFileFormatException.class);
  }
}
