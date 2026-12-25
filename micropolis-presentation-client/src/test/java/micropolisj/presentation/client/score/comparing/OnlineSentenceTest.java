package micropolisj.presentation.client.score.comparing;

import static micropolisj.presentation.client.score.comparing.Comparing.local;
import static micropolisj.presentation.client.score.comparing.Lists.entry;
import static micropolisj.presentation.client.score.comparing.Lists.list;
import static org.assertj.core.api.Assertions.assertThat;

import java.text.NumberFormat;
import java.util.Locale;
import micropolisj.presentation.client.score.reading.BoardView;
import micropolisj.presentation.client.score.reading.OwnStanding;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** What the view says above the rows. */
class OnlineSentenceTest {

  private final Comparing comparing = new Comparing();

  @BeforeEach
  void english() {
    Locale.setDefault(Locale.US);
  }

  private OnlineView answered(BoardView list) {
    comparing.getScores().add(local(1, 500));
    OnlineModel model = comparing.shown();
    comparing.getReader().answer(list);
    return model.view();
  }

  private static BoardView standing(boolean listed, @Nullable Integer share) {
    return list(16_240, new OwnStanding(500, 812, 16_240, share, 1200, listed), entry(1, 900));
  }

  @Test
  void tellsTheShareFirstThenThePlaceAndWhatIsMissing() {
    assertThat(answered(standing(/* listed= */ true, 5)).summary())
        .containsExactly("Top 5%, place 812 of 16,240", "1,200 points to the next rank");
  }

  @Test
  void saysThatTheResultWouldStandThere() {
    assertThat(answered(standing(/* listed= */ false, 5)).summary().getFirst())
        .isEqualTo("Top 5%, this would be place 812 of 16,240");
  }

  @Test
  void tellsThePlaceAloneInAShortList() {
    assertThat(answered(standing(/* listed= */ true, null)).summary().getFirst())
        .isEqualTo("Place 812 of 16,240");
  }

  @Test
  void writesSharesAndRanksAsGermanDoes() {
    Locale.setDefault(Locale.GERMANY);

    assertThat(answered(standing(/* listed= */ true, 5)).summary().getFirst())
        .isEqualTo("Top 5\u00a0%, Platz 812 von 16.240");
  }

  @Test
  void writesSharesAndRanksAsHindiDoes() {
    Locale hindi = Locale.forLanguageTag("hi-IN");
    Locale.setDefault(hindi);

    assertThat(answered(standing(/* listed= */ true, 5)).summary().getFirst())
        .contains(
            NumberFormat.getPercentInstance(hindi).format(0.05),
            NumberFormat.getIntegerInstance(hindi).format(16_240));
  }

  @Test
  void tellsTheNumberOfEntriesWithoutAResultOfTheOwn() {
    OnlineModel model = comparing.shown();
    comparing.getReader().answer(list(1, null, entry(1, 900)));

    assertThat(model.view().summary()).containsExactly("1 entry");
  }

  @Test
  void saysThatNobodyIsInAnEmptyList() {
    assertThat(answered(list(0, null)).summary()).containsExactly("Nobody is in this list yet.");
  }
}
