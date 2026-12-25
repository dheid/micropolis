package micropolisj.presentation.client.score.weekly;

import java.time.LocalDate;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.newcity.FixedMap;
import micropolisj.presentation.client.score.LocalScores;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.text.GuiStrings;

/**
 * The map of the week as one "new city" window offers it: the week is the one in which the window
 * was opened, even if another one begins while it is open.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class WeeklyOffer {

  private final LocalDate day;
  private final WeeklyCities cities;
  private final KeptScores scores;
  private final Executor ui;
  private final WeeklyTexts texts = new WeeklyTexts(GuiStrings.STRINGS, Locale.getDefault());

  /** Founds the city of the week, which takes a moment and may run off the UI thread. */
  public WeeklyCity find() {
    WeeklyMap map = WeeklyMap.onDay(day);
    return new WeeklyCity(
        map.week(),
        new FixedMap(cities.map(map), map.level()),
        texts.sentence(map.week(), map.level()));
  }

  /**
   * Hands the text of the player's best result on the map to {@code best}, once the results are
   * read; nothing without a result that used no aids. Only the UI thread may call it.
   */
  public void whenBestKnown(WeeklyCity city, Consumer<String> best) {
    scores.whenRead(list -> tell(list, city, best), ui);
  }

  private void tell(LocalScores list, WeeklyCity city, Consumer<String> best) {
    ScoreBoard board =
        new ScoreBoard(
            ScoreCategory.WEEKLY,
            city.week(),
            GameMode.MODERN,
            city.map().level(),
            /* aided= */ false);
    list.entries(board).stream()
        .findFirst()
        .ifPresent(entry -> best.accept(texts.best(entry.value())));
  }
}
