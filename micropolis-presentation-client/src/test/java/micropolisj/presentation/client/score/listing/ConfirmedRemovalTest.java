package micropolisj.presentation.client.score.listing;

import static micropolisj.presentation.client.score.listing.Results.TEN_YEARS;
import static micropolisj.presentation.client.score.listing.Results.entry;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import micropolisj.presentation.client.prompt.PromptDialog;
import micropolisj.presentation.client.prompt.PromptSpec;
import micropolisj.presentation.client.score.ScoreEntry;
import org.junit.jupiter.api.Test;

/** The question before a result is removed. */
class ConfirmedRemovalTest {

  private final List<ScoreEntry> forgotten = new ArrayList<>();

  private final List<PromptSpec> asked = new ArrayList<>();

  private void remove(int button) {
    PromptDialog dialog =
        spec -> {
          asked.add(spec);
          return CompletableFuture.completedStage(button);
        };
    new ConfirmedRemoval(dialog, forgotten::add).remove(entry(TEN_YEARS, 4, 900, 1));
  }

  @Test
  void namesTheCityInTheQuestion() {
    remove(1);

    assertThat(asked)
        .extracting(PromptSpec::message)
        .containsExactly("Remove the result of City 4 from the list? This cannot be undone.");
  }

  @Test
  void forgetsTheConfirmedResult() {
    remove(0);

    assertThat(forgotten).containsExactly(entry(TEN_YEARS, 4, 900, 1));
  }

  @Test
  void keepsTheResultOnCancel() {
    remove(1);

    assertThat(forgotten).isEmpty();
  }
}
