package micropolisj.presentation.client.score.announcing;

import static micropolisj.presentation.client.score.ScoreCategory.AFTER_10_YEARS;
import static micropolisj.presentation.client.score.ScoreCategory.AFTER_25_YEARS;
import static micropolisj.presentation.client.score.ScoreCategory.AFTER_50_YEARS;
import static micropolisj.presentation.client.score.ScoreCategory.RACE_TO_100_000;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;
import java.util.OptionalInt;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.notification.Notice;
import micropolisj.presentation.client.notification.NoticeKind;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.keeping.EnteredResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The words of the notice about new results. */
class ResultNoticeTest {

  private final Locale before = Locale.getDefault();

  @BeforeEach
  void speakEnglish() {
    Locale.setDefault(Locale.US);
  }

  @AfterEach
  void restoreTheLanguage() {
    Locale.setDefault(before);
  }

  private static String detail(EnteredResult result) {
    return ResultWording.notice(List.of(result)).detail();
  }

  @Test
  void callsTheFirstResultOfABoardTheFirst() {
    Notice notice = ResultWording.notice(List.of(Results.first(AFTER_10_YEARS, 35_000)));

    assertThat(notice)
        .extracting(Notice::title, Notice::lead, Notice::kind)
        .containsExactly("First Result", "After 10 Years", NoticeKind.MILESTONE);
  }

  @Test
  void callsABetterValueARecord() {
    Notice notice = ResultWording.notice(List.of(Results.after(AFTER_10_YEARS, 35_000, 30_800)));

    assertThat(notice.title()).isEqualTo("New Record");
  }

  @Test
  void saysThePointsAndWhatComesNextAfterAFirstResult() {
    assertThat(detail(Results.first(AFTER_10_YEARS, 35_000)))
        .isEqualTo("35,000 points.\n\nThe next mark is after 25 years.");
  }

  @Test
  void saysHowMuchMoreThanTheBestCity() {
    assertThat(detail(Results.after(AFTER_25_YEARS, 35_000, 30_800)))
        .isEqualTo(
            "35,000 points, 4,200 points more than your best city."
                + "\n\nThe next mark is after 50 years.");
  }

  @Test
  void saysThatABoardWithAidsIsOne() {
    ScoreBoard aided = new ScoreBoard(AFTER_10_YEARS, "", GameMode.MODERN, 1, /* aided= */ true);

    Notice notice = ResultWording.notice(List.of(Results.entered(aided, 1, OptionalInt.empty())));

    assertThat(notice.lead()).isEqualTo("After 10 Years (With Aids)");
  }

  @Test
  void putsResultsOfTheSameMomentUnderEachOther() {
    Notice notice =
        ResultWording.notice(
            List.of(Results.after(AFTER_50_YEARS, 900, 800), Results.first(RACE_TO_100_000, 96)));

    assertThat(notice)
        .extracting(Notice::title, Notice::lead, Notice::detail)
        .containsExactly(
            "New Record",
            "",
            "After 50 Years: 900 points, 100 points more than your best city."
                + "\n\nRace to 100,000 Residents: 2 years.");
  }
}
