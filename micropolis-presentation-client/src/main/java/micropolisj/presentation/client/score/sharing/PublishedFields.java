package micropolisj.presentation.client.score.sharing;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DecimalStyle;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import micropolisj.presentation.client.score.RunFacts;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.listing.DetailRow;
import micropolisj.presentation.client.score.listing.HighscoreLabels;
import micropolisj.presentation.client.score.listing.ResultStory;
import micropolisj.presentation.client.score.profile.PublicName;
import micropolisj.presentation.client.score.publishing.Sender;
import micropolisj.presentation.client.score.standing.StandingTexts;
import micropolisj.presentation.client.text.LocalizedNumbers;
import micropolisj.presentation.client.text.MenuKeySuffix;

/**
 * Everything that publishing a result sends, in words. {@code docs/HIGHSCORES.md} ("Data") lists
 * it; a field of the parcel that is missing here fails a test.
 *
 * @param entry the result
 * @param sender who publishes it
 * @param locale the language of the game
 */
record PublishedFields(ScoreEntry entry, Sender sender, Locale locale) {

  private static final String BOARD = "board";

  /** What everybody sees, the day being the one on which the server takes the result. */
  List<ShownField> shown(String country, LocalDate today) {
    ScoreBoard board = entry.board();
    String mode = board.mode().name().toLowerCase(Locale.ROOT);
    return List.of(
        new ShownField(BOARD, text("highscore.filter.category"), HighscoreLabels.category(board)),
        new ShownField(BOARD, menu("menu.options.mode"), menu("menu.options.mode." + mode)),
        new ShownField(BOARD, menu("menu.difficulty"), menu("menu.difficulty." + board.level())),
        value(),
        field("name", "name", PublicName.text(sender.profile().name(), locale)),
        field("country", "country", country),
        field("day", "day", day(today)),
        field("platform", "platform", text("highscore.publish.platform." + sender.platform())),
        new ShownField("game", text("highscore.detail.version"), sender.gameVersion()));
  }

  /** The facts that the check computes from the moves and publishes. */
  List<DetailRow> facts() {
    RunFacts facts = entry.facts();
    List<DetailRow> rows = new ArrayList<>(facts == null ? List.of() : ResultStory.cityRows(facts));
    Boolean chance = facts == null ? null : facts.disastersOn();
    if (chance != null) {
      rows.add(
          new DetailRow(
              text("highscore.publish.chance"),
              text(chance ? "highscore.publish.on" : "highscore.publish.off")));
    }
    // a result with aids is never sent
    rows.add(new DetailRow(text("highscore.filter.aids"), text("highscore.aids.without")));
    return rows;
  }

  /** What is sent and not published. */
  List<ShownField> alsoSent() {
    Stream<ShownField> always =
        Stream.of(secret("moves", "moves"), secret("key", "secret"), secret("id", "id"));
    return Stream.concat(
            always, sender.profile().groupHash().map(hash -> secret("group", "group")).stream())
        .toList();
  }

  private static ShownField secret(String field, String topic) {
    return field(field, topic, text("highscore.publish." + topic + ".value"));
  }

  private static ShownField field(String field, String topic, String value) {
    return new ShownField(field, text("highscore.publish." + topic), value);
  }

  private ShownField value() {
    boolean race = entry.board().category().isRace();
    return new ShownField(
        "value",
        text(race ? "highscore.column.time" : "highscore.column.points"),
        race
            ? StandingTexts.value(entry.value(), entry.board().category())
            : LocalizedNumbers.number(entry.value()));
  }

  private String day(LocalDate today) {
    return DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
        .withLocale(locale)
        .withDecimalStyle(DecimalStyle.of(locale))
        .format(today);
  }

  private static String menu(String key) {
    return MenuKeySuffix.removedFrom(text(key));
  }

  private static String text(String key) {
    return SharingTexts.text(key);
  }
}
