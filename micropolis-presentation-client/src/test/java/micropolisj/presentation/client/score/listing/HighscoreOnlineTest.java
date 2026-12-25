package micropolisj.presentation.client.score.listing;

import static micropolisj.presentation.client.score.listing.Results.TEN_YEARS;
import static micropolisj.presentation.client.score.listing.Results.entry;
import static micropolisj.presentation.client.score.listing.Results.founded;
import static micropolisj.presentation.client.score.listing.Results.scores;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import micropolisj.presentation.client.score.ScoreEntry;
import org.junit.jupiter.api.Test;

/** What the window of the highscores says about the online lists. */
class HighscoreOnlineTest {

  private final List<Runnable> watchers = new ArrayList<>();

  private final OnlineResults online =
      new OnlineResults() {
        @Override
        public Optional<String> word(ScoreEntry result) {
          return Optional.of("Being checked");
        }

        @Override
        public Optional<OnlineNote> detail(ScoreEntry result) {
          return Optional.of(new OnlineNote("Wait.", /* publishable= */ false));
        }

        @Override
        public Runnable subscribe(Runnable listener) {
          watchers.add(listener);
          return () -> watchers.remove(listener);
        }
      };

  private static HighscoreModel model(OnlineResults results) {
    HighscoreModel model = new HighscoreModel(founded(9), Optional.empty(), results);
    model.show(scores(entry(TEN_YEARS, 1, 900, 1)));
    return model;
  }

  @Test
  void saysTheStateInTheRow() {
    assertThat(model(online).view().rows())
        .extracting(HighscoreRow::online)
        .containsExactly("Being checked");
  }

  @Test
  void speaksTheStateWithTheRow() {
    assertThat(model(online).view().rows())
        .extracting(HighscoreRow::spoken)
        .allMatch(spoken -> spoken.endsWith(", Being checked"));
  }

  @Test
  void showsWhatTheMarkedResultSays() {
    assertThat(model(online).view().online())
        .contains(new OnlineNote("Wait.", /* publishable= */ false));
  }

  @Test
  void saysNothingInAGameWithoutTheOnlinePart() {
    assertThat(model(NoOnlineResults.NONE).view().online()).isEmpty();
  }

  @Test
  void tellsItsListenersWhenTheStateChanges() {
    List<String> changes = new ArrayList<>();
    model(online).subscribe(() -> changes.add("changed"));

    watchers.forEach(Runnable::run);

    assertThat(changes).containsExactly("changed");
  }

  @Test
  void stopsWatchingWithItsSubscription() {
    model(online).subscribe(() -> {}).run();

    assertThat(watchers).isEmpty();
  }

  @Test
  void namesTheMarkedResult() {
    assertThat(model(online).marked()).contains(entry(TEN_YEARS, 1, 900, 1));
  }
}
