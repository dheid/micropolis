package micropolisj.presentation.client.score.keeping;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.Collections;
import java.util.Set;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.RunFacts;
import micropolisj.presentation.client.score.RunOrigin;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

/** Which years of a run give a result. */
class ScoreKeeperYearsTest {

  @TempDir private Path folder;

  @Test
  void entersTheTenthYearWithItsPointsAndCourse() {
    FakeRunCity city = new FakeRunCity(folder).playing(RunStart.NEW_MAP, 9).followed();

    city.closeYears(10);

    assertThat(city.entries(ScoreCategory.AFTER_10_YEARS, "", /* aided= */ false))
        .containsExactly(
            new ScoreEntry(
                5,
                new ScoreBoard(
                    ScoreCategory.AFTER_10_YEARS, "", GameMode.MODERN, 1, /* aided= */ false),
                1000,
                FakeRunCity.DAY,
                "Springfield",
                Collections.nCopies(10, 1000),
                new RunOrigin(RunStart.NEW_MAP, 99),
                new RunFacts(
                    null, null, null, null, null, null, null, null, null, Set.of(), null)));
  }

  @ParameterizedTest
  @CsvSource({"AFTER_25_YEARS,25", "AFTER_50_YEARS,50"})
  void entersTheLaterMarks(ScoreCategory category, int years) {
    FakeRunCity city = new FakeRunCity(folder).playing(RunStart.CHALLENGE, years - 1).followed();

    city.closeYears(years);

    assertThat(city.entries(category, "", /* aided= */ false)).hasSize(1);
  }

  @Test
  void entersNothingForTheYearsItFoundClosed() {
    FakeRunCity city = new FakeRunCity(folder).playing(RunStart.NEW_MAP, 10).followed();

    city.closeYears(11);

    assertThat(city.entries(ScoreCategory.AFTER_10_YEARS, "", /* aided= */ false)).isEmpty();
  }

  @Test
  void keepsOneEntryOfARunThatGoesBackAndPlaysTheYearsAgain() {
    FakeRunCity city = new FakeRunCity(folder).playing(RunStart.NEW_MAP, 9).followed();
    city.closeYears(10);
    city.useAnAid();
    city.closeYears(8);
    city.closeYears(10);
    city.closeYears(8);

    city.closeYears(10);

    assertThat(city.entries(ScoreCategory.AFTER_10_YEARS, "", /* aided= */ true)).hasSize(1);
  }

  @ParameterizedTest
  @EnumSource(
      value = RunStart.class,
      names = {"WEEKLY", "SCENARIO"})
  void entersNoYearsForOtherStarts(RunStart start) {
    FakeRunCity city = new FakeRunCity(folder).playing(start, 9).followed();

    city.closeYears(10);

    assertThat(city.entries(ScoreCategory.AFTER_10_YEARS, "", /* aided= */ false)).isEmpty();
  }

  @Test
  void entersNothingForACityWithoutARun() {
    FakeRunCity city = new FakeRunCity(folder).followed();

    city.tell(MicropolisMessage.POP_10K_REACHED);

    assertThat(city.entries(ScoreCategory.RACE_TO_10_000, "", /* aided= */ false)).isEmpty();
  }
}
