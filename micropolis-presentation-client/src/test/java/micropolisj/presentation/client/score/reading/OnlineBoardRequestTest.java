package micropolisj.presentation.client.score.reading;

import static micropolisj.presentation.client.score.reading.Boards.falling;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.online.ListGroup;
import micropolisj.presentation.client.score.online.ListSpan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class OnlineBoardRequestTest {

  @TempDir private Path folder;

  private Boards boards;

  @BeforeEach
  void publish() {
    boards = new Boards(folder);
    boards.getServer().publish(falling(5));
  }

  @Test
  void asksNothingWhileTheSettingIsOff() {
    boards.setOnline(false);
    boards.show(null);

    assertThat(boards.getServer().getAsked()).isEmpty();
  }

  @Test
  void showsNoCopyWhileTheSettingIsOff() {
    boards.show(null);
    boards.setOnline(false);

    assertThat(boards.show(null)).isEqualTo(BoardView.unknown(/* loading= */ false, null));
  }

  @Test
  void asksNothingForFiveMinutes() {
    boards.show(null);
    boards.getClock().pass(Duration.ofMinutes(5).minusSeconds(1));
    boards.show(null);

    assertThat(boards.getServer().getAsked()).hasSize(2);
  }

  @Test
  void asksAgainAfterFiveMinutes() {
    boards.show(null);
    boards.later();
    boards.show(null);

    assertThat(boards.getServer().getAsked()).hasSize(4);
  }

  @Test
  void dropsTheAnswerForABoardThatIsNotShownAnyMore() {
    boards.setHolding(true);
    OnlineBoard board = boards.open();
    List<BoardView> first = new ArrayList<>();
    board.show(Boards.request(null), first::add);
    board.show(Boards.request(null), boards.getViews()::add);
    boards.getHeld().forEach(Runnable::run);

    assertThat(first).isEmpty();
  }

  @Test
  void asksNothingThatWasDropped() {
    boards.setHolding(true);
    OnlineBoard board = boards.open();
    board.show(Boards.request(null), boards.getViews()::add);
    board.drop();
    boards.getHeld().forEach(Runnable::run);

    assertThat(boards.getServer().getAsked()).isEmpty();
  }

  @Test
  void asksNothingAfterItIsClosed() {
    boards.setHolding(true);
    OnlineBoard board = boards.open();
    board.show(Boards.request(null), boards.getViews()::add);
    board.close();
    boards.getHeld().forEach(Runnable::run);

    assertThat(boards.getServer().getAsked()).isEmpty();
  }

  @Test
  void showsNoListOfAnotherBoard() {
    boards.getServer().publish("after-25-years/none/modern/medium/all/everyone", 7);
    boards
        .getServer()
        .copy(
            "after-25-years/none/modern/medium/all/everyone/summary.json",
            FakeLists.FOLDER + "/summary.json");

    assertThat(boards.show(null).problem()).isEqualTo(ListProblem.DAMAGED);
  }

  @Test
  void asksForAMapOfTheWeekInTheFolderOfItsWeek() {
    ScoreBoard weekly =
        new ScoreBoard(ScoreCategory.WEEKLY, "2027-W03", GameMode.MODERN, 1, /* aided= */ false);
    boards
        .open()
        .show(
            new BoardRequest(weekly, ListSpan.QUARTER, ListGroup.everyone(), null),
            boards.getViews()::add);

    assertThat(boards.getServer().getAsked())
        .containsExactly("weekly/2027-w03/modern/medium/2027-w03/everyone/summary.json");
  }
}
