package micropolisj.presentation.client.score.listing;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.prompt.PromptSpec;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.keeping.KeptScores;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Removing a published result from the local list. */
class ConfirmedRemovalOfPublishedTest {

  private static final ScoreBoard BOARD =
      new ScoreBoard(ScoreCategory.AFTER_10_YEARS, "", GameMode.MODERN, 1, /* aided= */ false);

  private static final ScoreEntry ENTRY =
      new ScoreEntry(
          1, BOARD, 100, LocalDate.of(2026, 12, 25), "Springfield", List.of(100), null, null);

  @TempDir private Path folder;

  private KeptScores scores;

  private final List<PromptSpec> asked = new ArrayList<>();

  private final List<ScoreEntry> removed = new ArrayList<>();

  private boolean reachable = true;

  private int button;

  private final PublishedResults published =
      new PublishedResults() {
        @Override
        public boolean isPublished(ScoreEntry entry) {
          return true;
        }

        @Override
        public CompletionStage<Boolean> remove(ScoreEntry entry) {
          removed.add(entry);
          return CompletableFuture.completedStage(reachable);
        }

        @Override
        public Optional<String> keyLine(ScoreEntry entry) {
          return Optional.empty();
        }
      };

  @BeforeEach
  void keepOne() {
    Locale.setDefault(Locale.ENGLISH);
    scores = new KeptScores(folder, Clock.systemUTC(), Runnable::run);
    scores.add(ENTRY);
  }

  private CompletionStage<Integer> answer(PromptSpec spec) {
    asked.add(spec);
    return CompletableFuture.completedStage(button);
  }

  private void removeFromTheList() {
    ConfirmedRemoval.from(this::answer, scores, published).remove(ENTRY);
  }

  @Test
  void offersThreeAnswersForAPublishedResult() {
    button = 2;

    removeFromTheList();

    assertThat(asked)
        .flatExtracting(PromptSpec::buttons)
        .containsExactly("Remove Both", "Only Here", "Cancel");
  }

  @Test
  void preselectsNothingThatDestroys() {
    button = 2;

    removeFromTheList();

    assertThat(asked).extracting(PromptSpec::defaultButton).containsExactly(2);
  }

  @Test
  void removesBoth() {
    removeFromTheList();

    assertThat(removed).containsExactly(ENTRY);
  }

  @Test
  void removesFromTheListWithBoth() {
    removeFromTheList();

    assertThat(scores.entries(BOARD)).isEmpty();
  }

  @Test
  void keepsTheResultWhenTheServerCannotBeReached() {
    reachable = false;

    removeFromTheList();

    assertThat(scores.entries(BOARD)).containsExactly(ENTRY);
  }

  @Test
  void asksTheServerNothingForOnlyHere() {
    button = 1;

    removeFromTheList();

    assertThat(removed).isEmpty();
  }

  @Test
  void removesFromTheListWithOnlyHere() {
    button = 1;

    removeFromTheList();

    assertThat(scores.entries(BOARD)).isEmpty();
  }
}
