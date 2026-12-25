package micropolisj.presentation.client.score.comparing;

import static micropolisj.presentation.client.score.comparing.Wording.text;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import micropolisj.presentation.client.score.RunFacts;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.listing.DetailRow;
import micropolisj.presentation.client.score.listing.HighscoreLabels;
import micropolisj.presentation.client.score.listing.ResultStory;
import micropolisj.presentation.client.score.online.ListRow;
import micropolisj.presentation.client.score.profile.PublicName;
import micropolisj.presentation.client.score.reading.BoardRequest;
import micropolisj.presentation.client.score.reading.OnlineRow;
import micropolisj.presentation.client.text.LocalizedNumbers;

/** The facts of the marked row. */
final class Facts {

  private Facts() {}

  static Optional<OnlineDetails> marked(
      OnlineRow row, BoardRequest request, Optional<ScoreEntry> own) {
    ListRow entry = row.entry();
    if (entry != null) {
      return Optional.of(listed(entry));
    }
    String title = Rows.unlistedName(Optional.ofNullable(request.own()));
    return own.map(result -> new OnlineDetails(title, local(result)));
  }

  private static OnlineDetails listed(ListRow entry) {
    List<DetailRow> rows = new ArrayList<>();
    String country = Rows.country(Optional.ofNullable(entry.country()));
    if (!country.isEmpty()) {
      rows.add(new DetailRow(text("highscore.publish.country"), country));
    }
    rows.add(new DetailRow(text("highscore.column.date"), HighscoreLabels.day(entry.day())));
    rows.add(
        new DetailRow(
            text("highscore.detail.platform"),
            text("highscore.online.group." + entry.platform().name())));
    rows.add(new DetailRow(text("highscore.detail.version"), entry.version()));
    RunFacts facts = entry.facts();
    if (facts != null) {
      rows.addAll(ResultStory.cityRows(facts));
    }
    String title = PublicName.text(entry.name(), LocalizedNumbers.gameLocale());
    return new OnlineDetails(title, rows);
  }

  private static List<DetailRow> local(ScoreEntry result) {
    List<DetailRow> rows = new ArrayList<>();
    String city = result.cityName().isEmpty() ? text("highscore.unnamed") : result.cityName();
    rows.add(new DetailRow(text("highscore.column.city"), city));
    rows.add(new DetailRow(text("highscore.column.date"), HighscoreLabels.day(result.day())));
    RunFacts facts = result.facts();
    if (facts != null) {
      rows.addAll(ResultStory.cityRows(facts));
    }
    return rows;
  }
}
