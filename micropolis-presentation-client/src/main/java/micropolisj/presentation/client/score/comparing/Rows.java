package micropolisj.presentation.client.score.comparing;

import static micropolisj.presentation.client.score.comparing.Wording.number;
import static micropolisj.presentation.client.score.comparing.Wording.text;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.listing.HighscoreLabels;
import micropolisj.presentation.client.score.online.ListRow;
import micropolisj.presentation.client.score.profile.PublicName;
import micropolisj.presentation.client.score.reading.BoardRequest;
import micropolisj.presentation.client.score.reading.BoardView;
import micropolisj.presentation.client.score.reading.OnlineRow;
import micropolisj.presentation.client.score.reading.OwnResult;
import micropolisj.presentation.client.score.reading.OwnStanding;
import micropolisj.presentation.client.score.reading.RowKind;
import micropolisj.presentation.client.score.sharing.CountryChoices;
import micropolisj.presentation.client.score.standing.StandingTexts;
import micropolisj.presentation.client.text.LocalizedNumbers;
import org.jspecify.annotations.Nullable;

/** The rows of a list in words. */
final class Rows {

  private Rows() {}

  /**
   * @param own the best result of the player on the board, which an own row that is not in the list
   *     shows
   */
  static List<OnlineRowText> words(BoardView list, BoardRequest request, Optional<ScoreEntry> own) {
    ScoreCategory category = request.board().category();
    List<OnlineRowText> rows = new ArrayList<>(list.rows().size());
    for (OnlineRow row : list.rows()) {
      ListRow entry = row.entry();
      if (row.kind() == RowKind.GAP) {
        rows.add(gap());
      } else if (entry == null) {
        rows.add(unlisted(list.own(), request.own(), own, category));
      } else {
        rows.add(listed(row, entry, category));
      }
    }
    return rows;
  }

  /** The name of the own result that is not in the list, which says why it has no rank. */
  static String unlistedName(Optional<OwnResult> own) {
    boolean sent = own.map(result -> !result.ids().isEmpty()).orElse(false);
    return text(sent ? "highscore.online.you.absent" : "highscore.online.you.unpublished");
  }

  static String country(Optional<String> code) {
    return code.map(value -> CountryChoices.name(value, LocalizedNumbers.gameLocale())).orElse("");
  }

  static String value(int value, ScoreCategory category) {
    return category.isRace() ? StandingTexts.value(value, category) : number(value);
  }

  private static OnlineRowText gap() {
    String spoken = text("highscore.online.gap");
    return new OnlineRowText(/* gap= */ true, "", "", "", "", "", /* own= */ false, spoken);
  }

  private static OnlineRowText listed(OnlineRow row, ListRow entry, ScoreCategory category) {
    boolean own = row.kind() == RowKind.OWN;
    Integer place = row.rank();
    String rank = place == null ? "" : number(place);
    String name =
        own
            ? text("highscore.online.you")
            : PublicName.text(entry.name(), LocalizedNumbers.gameLocale());
    String value = value(entry.value(), category);
    String country = country(Optional.ofNullable(entry.country()));
    String date = HighscoreLabels.day(entry.day());
    String spoken = text("highscore.online.row.spoken", rank, joined(name, value, country, date));
    return new OnlineRowText(/* gap= */ false, rank, value, name, country, date, own, spoken);
  }

  private static OnlineRowText unlisted(
      @Nullable OwnStanding standing,
      @Nullable OwnResult asked,
      Optional<ScoreEntry> own,
      ScoreCategory category) {
    String name = unlistedName(Optional.ofNullable(asked));
    String value = standing == null ? "" : value(standing.value(), category);
    String date = own.map(entry -> HighscoreLabels.day(entry.day())).orElse("");
    return new OnlineRowText(
        /* gap= */ false, "", value, name, "", date, /* own= */ true, joined(name, value, date));
  }

  private static String joined(String... parts) {
    return Stream.of(parts).filter(part -> !part.isEmpty()).collect(Collectors.joining(", "));
  }
}
