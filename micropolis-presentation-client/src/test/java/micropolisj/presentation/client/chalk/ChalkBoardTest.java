package micropolisj.presentation.client.chalk;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class ChalkBoardTest {
  private static final ChalkPoint START = new ChalkPoint(40, 40);
  private static final ChalkPoint END = new ChalkPoint(200, 40);

  private final ChalkBoard board = new ChalkBoard();

  private void drawLine() {
    board.begin(START);
    board.extend(END);
  }

  @Test
  void keepsTheLineThatWasDrawn() {
    drawLine();

    assertThat(board.lines()).containsExactly(new ChalkLine(List.of(START, END)));
  }

  @Test
  void addsNoPointWhereTheChalkRests() {
    board.begin(START);
    board.extend(START);

    assertThat(board.lines()).containsExactly(new ChalkLine(List.of(START)));
  }

  @Test
  void erasesTheWholeLineThatTheEraserTouches() {
    drawLine();

    board.eraseAt(new ChalkPoint(120, 46));

    assertThat(board.lines()).isEmpty();
  }

  @Test
  void keepsTheLinesBesideTheEraser() {
    drawLine();

    board.eraseAt(new ChalkPoint(120, 49));

    assertThat(board.lines()).hasSize(1);
  }

  @Test
  void showsHiddenChalkAgainWhenDrawingOn() {
    board.showOverlay(false);

    board.begin(START);

    assertThat(board.isShown()).isTrue();
  }

  @Test
  void showsHiddenChalkAgainWhenErasing() {
    board.showOverlay(false);

    board.eraseAt(START);

    assertThat(board.isShown()).isTrue();
  }

  @Test
  void keepsTheChalkWhileItIsHidden() {
    drawLine();

    board.showOverlay(false);

    assertThat(board.lines()).hasSize(1);
  }

  @Test
  void isWipedForAnotherCity() {
    drawLine();

    board.wipe();

    assertThat(board.lines()).isEmpty();
  }
}
