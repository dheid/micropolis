package micropolisj.presentation.client.score.publishing;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.google.common.io.ByteSource;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;
import java.util.Set;
import micropolisj.gameplay.run.RunAid;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.RunFacts;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.SubmissionState;
import micropolisj.presentation.client.score.keeping.KeptRecord;
import micropolisj.presentation.client.score.online.Platform;
import micropolisj.presentation.client.score.profile.ScoreProfile;
import micropolisj.presentation.client.setting.FakePreferenceStore;

/** Results, records and senders for the tests of publishing. */
final class Samples {

  static final String ID = "11111111-2222-3333-4444-555555555555";

  static final String SECRET = "a".repeat(64);

  static final ScoreBoard TEN_YEARS = board(/* aided= */ false);

  static final Submission SUBMISSION =
      new Submission(1, TEN_YEARS, 1554, ID, SECRET, SubmissionState.UNCONFIRMED);

  static final KeptRecord RECORD =
      new KeptRecord(/* logClosed= */ false, ByteSource.wrap("run".getBytes(UTF_8)));

  private Samples() {}

  static ScoreBoard board(boolean aided) {
    return new ScoreBoard(ScoreCategory.AFTER_10_YEARS, "", GameMode.MODERN, 1, aided);
  }

  static ScoreEntry entry(ScoreBoard board, Set<RunAid> aids) {
    return new ScoreEntry(
        1,
        board,
        1554,
        LocalDate.of(2026, 12, 25),
        "Springfield",
        List.of(1554),
        /* origin= */ null,
        new RunFacts(null, null, null, null, null, null, null, null, null, aids, "3.0.0"));
  }

  static ScoreEntry entry() {
    return entry(TEN_YEARS, Set.of());
  }

  static Sender sender(String country) {
    FakePreferenceStore preferences = new FakePreferenceStore();
    preferences.store("score.name", "3-4-4821");
    preferences.store("score.country", country);
    return new Sender(new ScoreProfile(preferences, new Random(1)), "3.1.0", Platform.DESKTOP);
  }
}
