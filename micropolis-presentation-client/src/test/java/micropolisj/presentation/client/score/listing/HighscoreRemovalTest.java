package micropolisj.presentation.client.score.listing;

import static micropolisj.presentation.client.score.listing.Results.RACE;
import static micropolisj.presentation.client.score.listing.Results.TEN_YEARS;
import static micropolisj.presentation.client.score.listing.Results.entry;
import static micropolisj.presentation.client.score.listing.Results.founded;
import static micropolisj.presentation.client.score.listing.Results.shown;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import micropolisj.presentation.client.score.ScoreEntry;
import org.junit.jupiter.api.Test;

/** Taking the marked result off the list. */
class HighscoreRemovalTest {

  private static final ResultRemoval YES = entry -> CompletableFuture.completedStage(true);

  private static final ResultRemoval NO = entry -> CompletableFuture.completedStage(false);

  private static HighscoreModel twoRows() {
    HighscoreModel model =
        shown(founded(9), entry(TEN_YEARS, 1, 900, 1), entry(TEN_YEARS, 2, 700, 2));
    model.select(1);
    return model;
  }

  @Test
  void asksForTheMarkedResult() {
    List<ScoreEntry> asked = new ArrayList<>();

    twoRows()
        .removeMarked(entry -> {
          asked.add(entry);
          return CompletableFuture.completedStage(false);
        });

    assertThat(asked).containsExactly(entry(TEN_YEARS, 2, 700, 2));
  }

  @Test
  void dropsTheRemovedResultAndMarksTheOneThatIsLeft() {
    HighscoreModel model = twoRows();

    model.removeMarked(YES);

    assertThat(List.of(model.view().rows().size(), model.view().selected())).containsExactly(1, 0);
  }

  @Test
  void keepsTheResultThatThePlayerWantsToKeep() {
    HighscoreModel model = twoRows();

    model.removeMarked(NO);

    assertThat(model.view().rows()).hasSize(2);
  }

  @Test
  void tellsThatTheQuestionWasAnswered() {
    HighscoreModel model = twoRows();

    model.removeMarked(NO);

    assertThat(model.view().questionsAnswered()).isEqualTo(1);
  }

  @Test
  void movesToAnotherBoardAfterTheLastResultOfOne() {
    HighscoreModel model = shown(founded(9), entry(TEN_YEARS, 1, 900, 2), entry(RACE, 2, 90, 1));

    model.removeMarked(YES);

    assertThat(model.view().rows()).extracting(HighscoreRow::city).containsExactly("City 2");
  }

  @Test
  void showsNothingAfterTheLastResult() {
    HighscoreModel model = shown(founded(9), entry(TEN_YEARS, 1, 900, 1));

    model.removeMarked(YES);

    assertThat(List.of(model.view().rows(), model.view().choices())).allMatch(List::isEmpty);
  }
}
