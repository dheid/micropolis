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
    return own.map(result -> new OnlineDetails(title, List.of(city(result)), local(result)));
  }

  private static OnlineDetails listed(ListRow entry) {
    List<String> about = new ArrayList<>();
    String country = Rows.country(Optional.ofNullable(entry.country()));
    if (!country.isEmpty()) {
      about.add(country);
    }
    about.add(text("highscore.online.group." + entry.platform().name()));
    about.add(HighscoreLabels.version(entry.version()));
    RunFacts facts = entry.facts();
    String title = PublicName.text(entry.name(), LocalizedNumbers.gameLocale());
    return new OnlineDetails(title, about, facts == null ? List.of() : ResultStory.cityRows(facts));
  }

  private static List<DetailRow> local(ScoreEntry result) {
    RunFacts facts = result.facts();
    return facts == null ? List.of() : ResultStory.cityRows(facts);
  }

  private static String city(ScoreEntry result) {
    return result.cityName().isEmpty() ? text("highscore.unnamed") : result.cityName();
  }
}
