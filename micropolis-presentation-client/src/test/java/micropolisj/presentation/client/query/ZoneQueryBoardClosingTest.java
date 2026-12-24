package micropolisj.presentation.client.query;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

/** The card of a query closes with the next action of the player, not with looking around. */
class ZoneQueryBoardClosingTest {
  private final ZoneQueryBoard board = new ZoneQueryBoard();
  private final ZoneAnswer answer =
      new ZoneAnswer(
          1, 2, "Park", List.of(), List.of(), List.of(), List.of(), "", ZoneDistrict.NONE);

  @Test
  void anActionOfThePlayerClosesTheCard() {
    board.show(answer);
    board.playerActed();

    assertThat(board.answer()).isEmpty();
  }

  @Test
  void escapeClosesTheCard() {
    board.show(answer);
    board.escape();

    assertThat(board.answer()).isEmpty();
  }

  @Test
  void escapeIsUsedUpWhenItClosedTheCard() {
    board.show(answer);

    assertThat(board.escape()).isTrue();
  }

  @Test
  void escapeIsLeftToOthersWithoutACard() {
    assertThat(board.escape()).isFalse();
  }

  @Test
  void aNewQueryReplacesTheCard() {
    board.show(answer);
    ZoneAnswer next =
        new ZoneAnswer(
            3, 4, "Road", List.of(), List.of(), List.of(), List.of(), "", ZoneDistrict.NONE);
    board.show(next);

    assertThat(board.answer()).contains(next);
  }
}
