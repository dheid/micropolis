package micropolisj.presentation.client.score.listing;

import static micropolisj.presentation.client.score.listing.Results.RACE;
import static micropolisj.presentation.client.score.listing.Results.TEN_YEARS;
import static micropolisj.presentation.client.score.listing.Results.entry;
import static micropolisj.presentation.client.score.listing.Results.founded;
import static micropolisj.presentation.client.score.listing.Results.shown;
import static micropolisj.presentation.client.score.listing.Results.text;
import static micropolisj.presentation.client.score.listing.Results.withoutRun;
import static org.assertj.core.api.Assertions.assertThat;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.standing.StandingTexts;
import micropolisj.presentation.client.text.LocalizedNumbers;
import org.junit.jupiter.api.Test;

/** What a row and the sentences below the list say. */
class HighscoreRowsTest {

  private static HighscoreModel ties() {
    return shown(
        founded(3),
        entry(TEN_YEARS, 1, 1500, 1),
        entry(TEN_YEARS, 2, 1500, 2),
        entry(TEN_YEARS, 3, 900, 3));
  }

  @Test
  void sharesAPlaceBetweenEqualValues() {
    assertThat(ties().view().rows()).extracting(HighscoreRow::rank).containsExactly("1", "1", "3");
  }

  @Test
  void writesPointsAndDateAsTheLanguageDoes() {
    HighscoreRow row = ties().view().rows().getFirst();

    assertThat(List.of(row.value(), row.date()))
        .containsExactly(
            LocalizedNumbers.number(1500),
            DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
                .withLocale(LocalizedNumbers.gameLocale())
                .format(LocalDate.of(2026, 12, 1)));
  }

  @Test
  void writesARaceAsATime() {
    HighscoreModel model = shown(withoutRun(), entry(RACE, 1, 50, 1));

    assertThat(model.view().rows().getFirst().value())
        .isEqualTo(StandingTexts.value(50, RACE.category()));
  }

  @Test
  void speaksARowOfThisCityAsOneSentence() {
    HighscoreRow row = ties().view().rows().get(2);

    assertThat(row.spoken())
        .isEqualTo(
            MessageFormat.format(
                text("highscore.row_this_city"),
                row.rank(),
                StandingTexts.value(900, TEN_YEARS.category()),
                "City 3",
                row.date()));
  }

  @Test
  void tellsWhereTheMarkedRowStands() {
    assertThat(ties().view().standing())
        .first()
        .isEqualTo(MessageFormat.format(text("highscore.place"), 3, 3));
  }

  @Test
  void tellsOfTheRowThatIsMarkedNext() {
    HighscoreModel model = ties();

    model.select(0);

    assertThat(model.view().standing()).contains(text("highscore.best"));
  }

  @Test
  void callsACityWithoutNameUnnamed() {
    HighscoreModel model =
        shown(
            withoutRun(),
            new ScoreEntry(1, TEN_YEARS, 1, LocalDate.of(2026, 12, 1), "", List.of()));

    assertThat(model.view().rows().getFirst().city()).isEqualTo(text("highscore.unnamed"));
  }

  @Test
  void saysWhyACityWithoutRunEntersNoList() {
    assertThat(shown(withoutRun()).view().note()).contains(text("highscore.no_run"));
  }

  @Test
  void saysNothingOfTheSortForACityWithARun() {
    assertThat(shown(founded(3)).view().note()).isEmpty();
  }
}
