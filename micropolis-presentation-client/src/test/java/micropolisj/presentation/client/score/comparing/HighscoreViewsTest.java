package micropolisj.presentation.client.score.comparing;

import static micropolisj.presentation.client.score.comparing.Comparing.RACE;
import static micropolisj.presentation.client.score.comparing.Comparing.TEN_YEARS;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.listing.HighscoreModel;
import micropolisj.presentation.client.score.listing.RunningCity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The window with both views. */
class HighscoreViewsTest {

  private final Comparing comparing = new Comparing();

  private final HighscoreModel mine =
      new HighscoreModel(new RunningCity(Optional.empty(), Optional.empty()));

  private final OnlineModel everyone = comparing.model();

  private final HighscoreViews views = new HighscoreViews(mine, everyone);

  @BeforeEach
  void english() {
    Locale.setDefault(Locale.US);
    comparing.getScores().add(result(TEN_YEARS, 1, 2));
    comparing.getScores().add(result(RACE, 2, 1));
    mine.show(comparing.getScores());
  }

  private static ScoreEntry result(ScoreBoard board, long run, int day) {
    return new ScoreEntry(run, board, 90, LocalDate.of(2026, 12, day), "City", List.of());
  }

  @Test
  void opensWithTheLocalList() {
    assertThat(views.getShown()).isEqualTo(HighscoreTab.MINE);
  }

  @Test
  void asksNothingWhileTheLocalListIsShown() {
    assertThat(comparing.getReader().getRequests()).isEmpty();
  }

  @Test
  void showsTheBoardOfTheLocalViewToEveryone() {
    views.show(HighscoreTab.EVERYONE);

    assertThat(everyone.getBoard()).isEqualTo(TEN_YEARS);
  }

  @Test
  void showsTheBoardChosenOnlineInTheLocalView() {
    views.show(HighscoreTab.EVERYONE);
    everyone.choose(OnlineFilter.CATEGORY, 3);
    everyone.choose(OnlineFilter.MODE, 0);
    everyone.choose(OnlineFilter.DIFFICULTY, 2);
    views.show(HighscoreTab.MINE);

    assertThat(mine.getBoard()).contains(RACE);
  }

  @Test
  void keepsTheLocalBoardWhereNothingWasChosenOnline() {
    ScoreBoard aided =
        new ScoreBoard(RACE.category(), "", RACE.mode(), RACE.level(), /* aided= */ true);
    comparing.getScores().add(result(aided, 3, 3));
    mine.show(comparing.getScores());
    mine.setBoard(aided);
    views.show(HighscoreTab.EVERYONE);
    views.show(HighscoreTab.MINE);

    assertThat(mine.marked()).map(ScoreEntry::board).contains(aided);
  }

  @Test
  void keepsTheBoardChosenOnlineOverAChangeOfView() {
    views.show(HighscoreTab.EVERYONE);
    everyone.choose(OnlineFilter.CATEGORY, 1);
    views.show(HighscoreTab.MINE);
    views.show(HighscoreTab.EVERYONE);

    assertThat(everyone.getBoard().category()).isEqualTo(ScoreCategory.AFTER_25_YEARS);
  }

  @Test
  void closesTheReaderWithTheWindow() {
    views.close();

    assertThat(comparing.getReader().getEnds()).containsExactly("close");
  }
}
