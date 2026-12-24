package micropolisj.presentation.client.query;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class ZoneQueryBoardTest {
  private final ZoneQueryBoard board = new ZoneQueryBoard();
  private final ZoneAnswer answer =
      new ZoneAnswer(
          1, 2, "Park", List.of(), List.of(), List.of(), List.of(), "", ZoneDistrict.NONE);

  @Test
  void startsWithoutAnAnswer() {
    assertThat(board.answer()).isEmpty();
  }

  @Test
  void showsTheLastAnswer() {
    board.show(answer);

    assertThat(board.answer()).contains(answer);
  }

  @Test
  void closesTheAnswer() {
    board.show(answer);
    board.dismiss();

    assertThat(board.answer()).isEmpty();
  }

  @Test
  void tellsNoOneWhenNothingWasOpen() {
    AtomicInteger changes = new AtomicInteger();
    board.subscribe(changes::incrementAndGet);

    board.dismiss();

    assertThat(changes).hasValue(0);
  }

  @Test
  void tellsItsViewsOfANewAnswer() {
    AtomicInteger changes = new AtomicInteger();
    board.subscribe(changes::incrementAndGet);

    board.show(answer);

    assertThat(changes).hasValue(1);
  }
}
