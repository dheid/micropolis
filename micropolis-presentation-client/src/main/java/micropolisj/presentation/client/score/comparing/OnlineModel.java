package micropolisj.presentation.client.score.comparing;

import static micropolisj.presentation.client.score.comparing.Wording.text;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import lombok.Getter;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.listing.ScoreFilter;
import micropolisj.presentation.client.score.reading.BoardRequest;
import micropolisj.presentation.client.score.reading.BoardView;

/**
 * Decides everything the view of the online lists shows. Only the thread of the user interface may
 * use it.
 */
public final class OnlineModel {

  private final OnlineSources sources;

  private final ChosenBoard board;

  private final ListFilters filters;

  private final ShownList shown;

  /** The group of friends of the player, as its dialog shows and changes it. */
  @Getter private final GroupModel group;

  public OnlineModel(OnlineSources sources) {
    this.sources = sources;
    board = new ChosenBoard(sources);
    ChosenGroup chosenGroup = new ChosenGroup(sources);
    filters = new ListFilters(sources, board, chosenGroup);
    shown = new ShownList(sources);
    group =
        new GroupModel(
            sources.profile(),
            sources.newCodes(),
            () -> {
              chosenGroup.dropLeftGroup();
              shown.follow(filters.request());
            });
  }

  /** Takes over the board of the local list, without asking for its list yet. */
  public void open(ScoreBoard local) {
    board.open(local);
    shown.ask(filters.request());
  }

  /** The board chosen here. */
  public ScoreBoard getBoard() {
    return board.getBoard();
  }

  /** The view came into sight. */
  public void activate() {
    shown.enter(filters.request());
  }

  /** The view is out of sight, so no answer is wanted. */
  public void leave() {
    shown.leave();
    sources.reader().drop();
  }

  /** Allows loading the lists, as the player chose to. */
  public void switchOn() {
    sources.setting().switchOn();
    shown.ask(filters.request());
  }

  /** Chooses the option with this index of a choice of the {@link #view()}. */
  public void choose(OnlineFilter filter, int option) {
    boolean changed =
        switch (filter) {
          case CATEGORY, MODE, DIFFICULTY ->
              board.choose(ScoreFilter.valueOf(filter.name()), option);
          case SPAN, GROUP -> filters.choose(filter, option);
        };
    if (changed) {
      shown.ask(filters.request());
    }
  }

  /** Chooses whose country the list is of; the country that is published stays as it is. */
  public void chooseCountry(String code) {
    if (filters.chooseCountry(code)) {
      shown.ask(filters.request());
    }
  }

  /** Marks the row with this index. */
  public void select(int row) {
    shown.select(row);
  }

  /** Calls the listener after every change; the result ends the subscription. */
  public Runnable subscribe(Runnable listener) {
    return shown.subscribe(listener);
  }

  /** Drops what is on its way and asks nothing more. */
  public void close() {
    sources.reader().close();
  }

  public OnlineView view() {
    ScoreBoard chosen = board.getBoard();
    boolean on = sources.setting().isOn();
    Optional<BoardRequest> request = shown.getRequest();
    Optional<BoardView> list = on ? shown.getList() : Optional.empty();
    Optional<ScoreEntry> own = OwnResults.best(sources.scores().get(), chosen);
    List<String> summary =
        filters.needsCountry()
            ? List.of(text("highscore.online.country.choose"))
            : list.map(view -> Sentences.summary(view, chosen.category())).orElse(List.of());
    List<OnlineRowText> rows =
        list.map(view -> Rows.words(view, request.orElseThrow(), own)).orElse(List.of());
    int selected = rows.isEmpty() ? 0 : shown.getSelected();
    Optional<OnlineDetails> details =
        rows.isEmpty()
            ? Optional.empty()
            : Facts.marked(list.orElseThrow().rows().get(selected), request.orElseThrow(), own);
    return new OnlineView(
        on,
        Stream.concat(board.list().stream(), filters.list().stream()).toList(),
        filters.country(),
        board.aidsNote(),
        summary,
        Sentences.status(list.orElse(null), on && request.isPresent(), sources.clock()),
        text(chosen.category().isRace() ? "highscore.column.time" : "highscore.column.points"),
        rows,
        selected,
        details);
  }
}
