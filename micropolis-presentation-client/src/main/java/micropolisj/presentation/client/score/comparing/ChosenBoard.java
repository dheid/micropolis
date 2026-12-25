package micropolisj.presentation.client.score.comparing;

import static micropolisj.presentation.client.score.comparing.Wording.text;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.LocalScores;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.listing.AllBoardChoices;
import micropolisj.presentation.client.score.listing.ScoreFilter;
import micropolisj.presentation.client.score.weekly.WeekBoards;

/** The board chosen above the list. */
@RequiredArgsConstructor
final class ChosenBoard {

  private final OnlineSources sources;

  @Getter(AccessLevel.PACKAGE)
  private ScoreBoard board =
      new ScoreBoard(ScoreCategory.AFTER_10_YEARS, "", GameMode.MODERN, 1, /* aided= */ false);

  private boolean aidsLeftOut;

  Optional<String> aidsNote() {
    return aidsLeftOut ? Optional.of(text("highscore.online.no_aids")) : Optional.empty();
  }

  /** Takes over the board of the local list, without its aids. */
  void open(ScoreBoard local) {
    aidsLeftOut = local.aided();
    board =
        new ScoreBoard(
            local.category(), local.subject(), local.mode(), local.level(), /* aided= */ false);
  }

  List<OnlineChoice> list() {
    return AllBoardChoices.choices(boards(), board).stream()
        .map(choice ->
            new OnlineChoice(
                OnlineFilter.valueOf(choice.filter().name()),
                choice.label(),
                choice.options(),
                choice.chosen()))
        .toList();
  }

  /** Chooses an option; whether that changed the board. */
  boolean choose(ScoreFilter filter, int option) {
    ScoreBoard next = AllBoardChoices.choose(boards(), board, filter, option);
    if (next.equals(board)) {
      return false;
    }
    board = next;
    aidsLeftOut = false;
    return true;
  }

  private List<ScoreBoard> boards() {
    List<ScoreBoard> local =
        new ArrayList<>(sources.scores().get().map(LocalScores::boards).orElse(List.of()));
    // the chosen board is always among the choices, whatever it is
    local.add(board);
    LocalDate today = LocalDate.ofInstant(sources.clock().instant(), ZoneOffset.UTC);
    List<ScoreBoard> boards =
        new ArrayList<>(AllBoardChoices.everyBoard(local, WeekBoards.ofDay(today)));
    if (!boards.contains(board)) {
      boards.add(board);
    }
    return boards;
  }
}
