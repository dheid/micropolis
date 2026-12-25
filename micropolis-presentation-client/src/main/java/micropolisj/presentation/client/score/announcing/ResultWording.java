package micropolisj.presentation.client.score.announcing;

import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.Collectors;
import micropolisj.presentation.client.notification.Notice;
import micropolisj.presentation.client.notification.NoticeKind;
import micropolisj.presentation.client.score.ChallengeTarget;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.keeping.EnteredResult;
import micropolisj.presentation.client.score.standing.Standing;
import micropolisj.presentation.client.score.standing.StandingTexts;

/** The words about results. */
final class ResultWording {

  private static final String PARAGRAPH = "\n\n";

  private ResultWording() {}

  /** Whether the result is the first of its board or better than all before. */
  static boolean isNews(EnteredResult result) {
    OptionalInt best = result.bestBefore();
    return best.isEmpty()
        || result.entry().board().category().compare(result.entry().value(), best.getAsInt()) < 0;
  }

  /**
   * The line of the messages: the whole news for one, else the place and what is missing to the
   * next one.
   */
  static String line(EnteredResult result, Standing standing) {
    ScoreBoard board = result.entry().board();
    if (isNews(result)) {
      return BoardTexts.text(
          "highscore.news.line", title(List.of(result)), BoardTexts.name(board), sentence(result));
    }
    ScoreCategory category = board.category();
    String value = StandingTexts.value(result.entry().value(), category);
    String place = StandingTexts.place(standing);
    return StandingTexts.next(standing, category)
        .map(next ->
            BoardTexts.text(
                "highscore.news.other_next", BoardTexts.name(board), value, place, next))
        .orElseGet(
            () -> BoardTexts.text("highscore.news.other", BoardTexts.name(board), value, place));
  }

  /** The notice about the news of one moment. */
  static Notice notice(List<EnteredResult> news) {
    EnteredResult first = news.getFirst();
    boolean single = news.size() == 1;
    String lead = single ? BoardTexts.name(first.entry().board()) : "";
    String detail =
        single
            ? NextMark.after(first, sentence(first), PARAGRAPH)
            : news.stream()
                .map(result ->
                    NextMark.after(
                        result, BoardTexts.ofBoard(result.entry().board(), sentence(result)), "\n"))
                .collect(Collectors.joining(PARAGRAPH));
    return new Notice(title(news), lead, detail, "", NoticeKind.MILESTONE, null, "");
  }

  /** The notice about the news of one moment, in other words if a challenge was reached. */
  static Notice notice(List<EnteredResult> news, Map<EnteredResult, ChallengeTarget> reached) {
    Notice usual = notice(news);
    if (reached.isEmpty()) {
      return usual;
    }
    String detail =
        reached.entrySet().stream()
            .map(met -> challenge(met.getKey(), met.getValue()))
            .collect(Collectors.joining(PARAGRAPH));
    return new Notice(
        BoardTexts.text("highscore.challenge.reached"),
        BoardTexts.name(reached.keySet().iterator().next().entry().board()),
        detail,
        "",
        NoticeKind.MILESTONE,
        null,
        "");
  }

  /** The line of the messages about a challenge that was reached. */
  static String challengeLine(EnteredResult result, ChallengeTarget target) {
    return BoardTexts.text(
        "highscore.news.line",
        BoardTexts.text("highscore.challenge.reached"),
        BoardTexts.name(result.entry().board()),
        challenge(result, target));
  }

  private static String challenge(EnteredResult result, ChallengeTarget target) {
    ScoreCategory category = target.category();
    return BoardTexts.text(
        "highscore.challenge.reached.detail",
        StandingTexts.value(result.entry().value(), category),
        StandingTexts.value(target.target(), category));
  }

  /**
   * What a lost scenario still tells.
   *
   * @param bestWin the points of the best win on the board, empty without one
   */
  static String lost(ScoreBoard board, int points, OptionalInt bestWin) {
    ScoreCategory category = board.category();
    String reached = StandingTexts.value(points, category);
    if (bestWin.isEmpty()) {
      return BoardTexts.ofBoard(board, BoardTexts.text("highscore.lost.first", reached));
    }
    int difference = category.compare(points, bestWin.getAsInt());
    String key =
        difference == 0
            ? "highscore.lost.same"
            : difference < 0 ? "highscore.lost.more" : "highscore.lost.fewer";
    String apart = StandingTexts.value(Math.abs(points - bestWin.getAsInt()), category);
    return BoardTexts.ofBoard(board, BoardTexts.text(key, reached, apart));
  }

  private static String title(List<EnteredResult> news) {
    boolean first = news.stream().allMatch(result -> result.bestBefore().isEmpty());
    return BoardTexts.text(first ? "highscore.news.first" : "highscore.news.record");
  }

  private static String sentence(EnteredResult result) {
    ScoreCategory category = result.entry().board().category();
    int value = result.entry().value();
    String reached = StandingTexts.value(value, category);
    OptionalInt best = result.bestBefore();
    if (best.isEmpty()) {
      return BoardTexts.text("highscore.news.value", reached);
    }
    String apart = StandingTexts.value(Math.abs(value - best.getAsInt()), category);
    String key = category.isRace() ? "highscore.news.faster" : "highscore.news.more";
    return BoardTexts.text(result.ownBest() ? key + "_than_before" : key, reached, apart);
  }
}
