package micropolisj.presentation.client.score.listing;

import static org.assertj.core.api.Assertions.assertThat;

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
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** The questions before a published result is removed, from the Internet or from the list. */
class ConfirmedWithdrawalTest {

  private static final ScoreBoard BOARD =
      new ScoreBoard(ScoreCategory.AFTER_10_YEARS, "", GameMode.MODERN, 1, /* aided= */ false);

  private static final ScoreEntry ENTRY =
      new ScoreEntry(
          1, BOARD, 100, LocalDate.of(2026, 12, 25), "Springfield", List.of(100), null, null);

  private final List<PromptSpec> asked = new ArrayList<>();

  private final List<ScoreEntry> removed = new ArrayList<>();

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
          return CompletableFuture.completedStage(true);
        }

        @Override
        public Optional<String> keyLine(ScoreEntry entry) {
          return Optional.empty();
        }
      };

  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  private CompletionStage<Integer> answer(PromptSpec spec) {
    asked.add(spec);
    return CompletableFuture.completedStage(button);
  }

  private void unpublish() {
    new ConfirmedWithdrawal(this::answer, published).remove(ENTRY);
  }

  @Test
  void saysThatTheLocalResultStays() {
    unpublish();

    assertThat(asked)
        .extracting(PromptSpec::message)
        .containsExactly(
            "Remove the result of Springfield from the Internet? It stays on this computer.");
  }

  @Test
  void removesFromTheInternetAfterTheQuestion() {
    unpublish();

    assertThat(removed).containsExactly(ENTRY);
  }

  @Test
  void removesNothingWhenCancelled() {
    button = 1;

    unpublish();

    assertThat(removed).isEmpty();
  }
}
