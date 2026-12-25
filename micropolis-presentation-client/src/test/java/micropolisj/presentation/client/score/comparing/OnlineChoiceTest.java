package micropolisj.presentation.client.score.comparing;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.online.ListGroup;
import micropolisj.presentation.client.score.online.ListSpan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The choices that lead to an online list. */
class OnlineChoiceTest {

  private final Comparing comparing = new Comparing();

  @BeforeEach
  void english() {
    Locale.setDefault(Locale.US);
  }

  @Test
  void offersSpanAndGroupAfterTheChoicesOfTheBoard() {
    assertThat(comparing.shown().view().choices())
        .extracting(OnlineChoice::filter)
        .containsExactly(OnlineFilter.values());
  }

  @Test
  void offersThisQuarterFirst() {
    assertThat(comparing.shown().view().choices().get(3).options())
        .containsExactly("This Quarter", "This Week", "All Time");
  }

  @Test
  void asksForTheChosenGroup() {
    comparing.shown().choose(OnlineFilter.GROUP, 2);

    assertThat(comparing.getReader().last().group().pathPart()).isEqualTo("platform-android");
  }

  @Test
  void keepsSpanAndGroupForTheNextWindow() {
    OnlineModel first = comparing.shown();
    first.choose(OnlineFilter.SPAN, 2);
    first.choose(OnlineFilter.GROUP, 1);

    comparing.shown();

    assertThat(comparing.getReader().last())
        .extracting("span", "group")
        .containsExactly(ListSpan.ALL, new ListGroup("platform-desktop"));
  }

  @Test
  void hasNoSpanForAMapOfTheWeek() {
    OnlineModel model = comparing.model();
    model.open(
        new ScoreBoard(ScoreCategory.WEEKLY, "2027-W01", GameMode.MODERN, 1, /* aided= */ false));

    assertThat(model.view().choices())
        .extracting(OnlineChoice::filter)
        .doesNotContain(OnlineFilter.SPAN);
  }
}
