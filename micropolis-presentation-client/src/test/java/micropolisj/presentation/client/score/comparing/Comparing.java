package micropolisj.presentation.client.score.comparing;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.LocalScores;
import micropolisj.presentation.client.score.RunFacts;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.SubmissionState;
import micropolisj.presentation.client.score.profile.GroupCode;
import micropolisj.presentation.client.score.profile.ScoreProfile;
import micropolisj.presentation.client.setting.FakePreferenceStore;

/** A view of the online lists with fakes around it, and the lists they answer with. */
final class Comparing {

  static final ScoreBoard TEN_YEARS =
      new ScoreBoard(ScoreCategory.AFTER_10_YEARS, "", GameMode.MODERN, 1, /* aided= */ false);

  static final ScoreBoard RACE =
      new ScoreBoard(ScoreCategory.RACE_TO_10_000, "", GameMode.CLASSIC, 2, /* aided= */ false);

  static final Instant NOW = Instant.parse("2027-01-06T15:30:00Z");

  @Getter private final FakeReader reader = new FakeReader();
  @Getter private final FakePreferenceStore preferences = new FakePreferenceStore();
  @Getter private final LocalScores scores = new LocalScores();
  @Getter @Setter private boolean on = true;
  @Getter private final ScoreProfile profile = new ScoreProfile(preferences, new Random(1));

  void setProfileCountry(String code) {
    profile.chooseCountry(code);
  }

  /** A view as the window makes it, with what is kept in the preferences by now. */
  OnlineModel model() {
    return new OnlineModel(
        new OnlineSources(
            reader,
            new OnlineSetting() {
              @Override
              public boolean isOn() {
                return on;
              }

              @Override
              public void switchOn() {
                on = true;
              }
            },
            preferences,
            profile,
            () -> Optional.of(scores),
            Clock.fixed(NOW, ZoneOffset.UTC),
            () -> GroupCode.create(new SecureRandom())));
  }

  /** A view that is in sight. */
  OnlineModel shown() {
    OnlineModel model = model();
    model.activate();
    return model;
  }

  static ScoreEntry local(long run, int value) {
    return new ScoreEntry(
        run,
        TEN_YEARS,
        value,
        LocalDate.of(2026, 12, 30),
        "City " + run,
        List.of(),
        /* origin= */ null,
        facts());
  }

  static RunFacts facts() {
    return new RunFacts(
        12_000, 640, 55, 3000, 0, 7, 2, /* disastersOn= */ true, "TRAFFIC", Set.of(), "3.11.0");
  }

  static Submission submission(long run, int value, int number, SubmissionState state) {
    return new Submission(run, TEN_YEARS, value, publicationId(number), "a".repeat(64), state);
  }

  static String publicationId(int number) {
    return String.format(Locale.ROOT, "00000000-0000-4000-8000-%012d", number);
  }
}
