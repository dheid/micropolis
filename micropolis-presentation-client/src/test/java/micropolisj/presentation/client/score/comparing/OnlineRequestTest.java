package micropolisj.presentation.client.score.comparing;

import static micropolisj.presentation.client.score.comparing.Comparing.TEN_YEARS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.presentation.client.score.online.ListSpan;
import micropolisj.presentation.client.score.reading.BoardRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** When the server is asked. */
class OnlineRequestTest {

  private final Comparing comparing = new Comparing();

  @BeforeEach
  void english() {
    Locale.setDefault(Locale.US);
  }

  @Test
  void asksNothingBeforeTheViewIsShown() {
    OnlineModel model = comparing.model();
    model.open(TEN_YEARS);
    model.choose(OnlineFilter.SPAN, 1);

    assertThat(comparing.getReader().getRequests()).isEmpty();
  }

  @Test
  void asksOnceWhenTheViewIsShown() {
    comparing.shown();

    assertThat(comparing.getReader().getRequests()).hasSize(1);
  }

  @Test
  void asksNothingWithoutTheOptIn() {
    comparing.setOn(false);
    OnlineModel model = comparing.shown();
    model.choose(OnlineFilter.SPAN, 1);

    assertThat(comparing.getReader().getRequests()).isEmpty();
  }

  @Test
  void asksOnceAfterTheButtonOfTheOptIn() {
    comparing.setOn(false);
    comparing.shown().switchOn();

    assertThat(comparing.getReader().getRequests()).hasSize(1);
  }

  @Test
  void asksOnceForAChangedChoice() {
    comparing.shown().choose(OnlineFilter.SPAN, 1);

    assertThat(comparing.getReader().getRequests())
        .extracting(BoardRequest::span)
        .containsExactly(ListSpan.QUARTER, ListSpan.WEEK);
  }

  @Test
  void asksNothingForTheChoiceThatIsMade() {
    comparing.shown().choose(OnlineFilter.SPAN, 0);

    assertThat(comparing.getReader().getRequests()).hasSize(1);
  }

  @Test
  void asksNothingForAMarkedRow() {
    OnlineModel model = comparing.shown();
    comparing.getReader().answer(Lists.list(2, null, Lists.entry(1, 900), Lists.entry(2, 800)));
    model.select(1);

    assertThat(comparing.getReader().getRequests()).hasSize(1);
  }

  @Test
  void dropsWhatIsOnItsWayWhenTheViewIsLeft() {
    comparing.shown().leave();

    assertThat(comparing.getReader().getEnds()).containsExactly("drop");
  }

  @Test
  void closesTheReaderWithTheWindow() {
    comparing.shown().close();

    assertThat(comparing.getReader().getEnds()).containsExactly("close");
  }
}
