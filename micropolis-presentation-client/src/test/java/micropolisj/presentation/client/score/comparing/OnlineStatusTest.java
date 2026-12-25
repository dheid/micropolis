package micropolisj.presentation.client.score.comparing;

import static micropolisj.presentation.client.score.comparing.Comparing.NOW;
import static micropolisj.presentation.client.score.comparing.Comparing.local;
import static micropolisj.presentation.client.score.comparing.Lists.entry;
import static micropolisj.presentation.client.score.comparing.Lists.list;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;
import java.util.Locale;
import micropolisj.presentation.client.score.reading.BoardView;
import micropolisj.presentation.client.score.reading.ListProblem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** How old the list is and why it is missing. */
class OnlineStatusTest {

  private final Comparing comparing = new Comparing();

  @BeforeEach
  void english() {
    Locale.setDefault(Locale.US);
  }

  private OnlineView answered(BoardView list) {
    comparing.getScores().add(local(1, 500));
    OnlineModel model = comparing.shown();
    comparing.getReader().answer(list);
    return model.view();
  }

  @Test
  void tellsHowOldTheListIs() {
    assertThat(answered(list(1, null, entry(1, 900))).status())
        .containsExactly("As of 3:30\u202fPM");
  }

  @Test
  void tellsTheDayOfAListThatIsNotOfToday() {
    assertThat(
            answered(Lists.old(NOW.minus(Duration.ofDays(2)), /* loading= */ true, null)).status())
        .containsExactly("As of Jan 4, 2027, 3:30\u202fPM", "A newer list is being loaded.");
  }

  @Test
  void saysThatTheListIsBeingLoaded() {
    assertThat(answered(Lists.none(/* loading= */ true, null)).status())
        .containsExactly("The list is being loaded…");
  }

  @Test
  void saysWhatIsShownWithoutAConnection() {
    assertThat(answered(Lists.old(NOW, /* loading= */ false, ListProblem.OFFLINE)).status())
        .containsExactly(
            "The server could not be reached.",
            "You see the list as of 3:30\u202fPM. “My Results” works as before.");
  }

  @Test
  void saysThatThereIsNothingToShowWithoutAConnection() {
    assertThat(answered(Lists.none(/* loading= */ false, ListProblem.OFFLINE)).status())
        .containsExactly(
            "The server could not be reached.",
            "There is no list to show. “My Results” works as before.");
  }

  @Test
  void hasASentenceForEachProblem() {
    assertThat(List.of(ListProblem.values()).stream().map(Sentences::problem).distinct())
        .hasSize(ListProblem.values().length);
  }
}
