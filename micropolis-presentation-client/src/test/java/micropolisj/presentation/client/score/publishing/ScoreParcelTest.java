package micropolisj.presentation.client.score.publishing;

import static micropolisj.presentation.client.score.publishing.Samples.RECORD;
import static micropolisj.presentation.client.score.publishing.Samples.SUBMISSION;
import static micropolisj.presentation.client.score.publishing.Samples.entry;
import static micropolisj.presentation.client.score.publishing.Samples.sender;
import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.io.ByteSource;
import java.util.Set;
import micropolisj.gameplay.run.RunAid;
import micropolisj.presentation.client.score.keeping.KeptRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ScoreParcelTest {

  private static final String VERSION = "3.1.0";

  /** SHA-256 of 64 times the letter a. */
  private static final String KEY =
      "ffe054fe7ae0cb6dc65c3af9b61d5209f439851db43d0ba5997337df154668eb";

  @Test
  void holdsTheFieldsOfTheServer() {
    assertThat(ScoreParcel.pack(entry(), RECORD, sender("DE"), SUBMISSION))
        .isEqualTo(
            new ScoreParcel(
                Samples.ID,
                KEY,
                VERSION,
                "after-10-years/none/modern/medium",
                1554,
                "3-4-4821",
                "desktop",
                "DE",
                /* group= */ null,
                "cnVu"));
  }

  @Test
  void isNotMadeOfAnAidedResult() {
    assertThat(
            ScoreParcel.pack(
                entry(Samples.board(/* aided= */ true), Set.of(RunAid.WENT_BACK)),
                RECORD,
                sender(""),
                SUBMISSION))
        .isEqualTo(NotSent.AIDED);
  }

  @Test
  void isNotMadeOfACityWithMods() {
    assertThat(
            NotSent.reasonFor(
                entry(Samples.board(/* aided= */ true), Set.of(RunAid.MODS)), RECORD, VERSION))
        .contains(NotSent.MODS);
  }

  @Test
  void isNotMadeOfAResultWithAClosedLog() {
    assertThat(NotSent.reasonFor(entry(), new KeptRecord(/* logClosed= */ true, null), VERSION))
        .contains(NotSent.LOG_CLOSED);
  }

  @Test
  void isNotMadeOfAResultWithoutARecord() {
    assertThat(NotSent.reasonFor(entry(), new KeptRecord(/* logClosed= */ false, null), VERSION))
        .contains(NotSent.NO_RECORD);
  }

  @ParameterizedTest
  @ValueSource(strings = {"3.1.0-SNAPSHOT", "3.1", "dev", "03.1.0", "3.1.0-1", ""})
  void isNotMadeByAGameThatIsNoRelease(String version) {
    assertThat(NotSent.reasonFor(entry(), RECORD, version)).contains(NotSent.NO_RELEASE);
  }

  @Test
  void isNotMadeOfARecordThatTheServerCannotTake() {
    KeptRecord large =
        new KeptRecord(/* logClosed= */ false, ByteSource.wrap(new byte[(1 << 20) + 1]));

    assertThat(NotSent.reasonFor(entry(), large, VERSION)).contains(NotSent.TOO_LARGE);
  }

  @Test
  void isMadeOfARecordOfTheLargestSize() {
    KeptRecord largest = new KeptRecord(/* logClosed= */ false, ByteSource.wrap(new byte[1 << 20]));

    assertThat(NotSent.reasonFor(entry(), largest, VERSION)).isEmpty();
  }
}
