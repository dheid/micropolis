package micropolisj.presentation.client.score.sharing;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.gameplay.replay.RunRecord;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.RunFacts;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.ScoreFile;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.SubmissionState;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.listing.OnlineNote;
import micropolisj.presentation.client.score.online.Platform;
import micropolisj.presentation.client.score.profile.ScoreProfile;
import micropolisj.presentation.client.score.publishing.Sender;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import org.jspecify.annotations.Nullable;

/** A player on the 25th of December 2026 with a list in a folder and a server. */
final class Sharing {

  static final LocalDate TODAY = LocalDate.of(2026, 12, 25);

  static final ScoreBoard TEN_YEARS =
      new ScoreBoard(ScoreCategory.AFTER_10_YEARS, "", GameMode.MODERN, 1, /* aided= */ false);

  static final ScoreBoard RACE =
      new ScoreBoard(ScoreCategory.RACE_TO_10_000, "", GameMode.MODERN, 1, /* aided= */ false);

  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2026-12-25T12:00:00Z"), ZoneOffset.UTC);

  @Getter(AccessLevel.PACKAGE)
  private final FakeServer server = new FakeServer();

  @Getter(AccessLevel.PACKAGE)
  private final FakePreferenceStore preferences = new FakePreferenceStore();

  @Getter(AccessLevel.PACKAGE)
  private final ScoreProfile profile = new ScoreProfile(preferences, new Random(1));

  private final Path folder;

  @Getter(AccessLevel.PACKAGE)
  private final KeptScores scores;

  @Getter(AccessLevel.PACKAGE)
  private final SharedResults shared;

  Sharing(Path folder) {
    this(folder, "3.1.0");
  }

  Sharing(Path folder, String version) {
    this.folder = folder;
    Locale.setDefault(Locale.ENGLISH);
    preferences.store("score.name", "3-4-4821");
    scores = new KeptScores(folder, CLOCK, Runnable::run);
    shared =
        SharedResults.create(
            scores,
            server,
            profile,
            new Sender(profile, version, Platform.DESKTOP),
            CLOCK,
            Runnable::run);
  }

  static ScoreEntry entry(ScoreBoard board, long run, int value) {
    return new ScoreEntry(
        run,
        board,
        value,
        TODAY,
        "Springfield",
        List.of(value),
        /* origin= */ null,
        new RunFacts(
            2000, 500, 60, 100, 0, 7, 1, /* disastersOn= */ true, null, Set.of(), "3.1.0"));
  }

  /** A result of the player with the record of its run. */
  ScoreEntry reached(ScoreBoard board, long run, int value) {
    ScoreEntry entry = entry(board, run, value);
    scores.add(entry);
    scores
        .getRecords()
        .keep(
            entry,
            Optional.of(
                new RunRecord(
                    RunStart.NEW_MAP,
                    /* scenario= */ null,
                    /* seed= */ 5,
                    /* id= */ run,
                    /* level= */ 1,
                    GameMode.MODERN,
                    Set.copyOf(GameMode.MODERN.startingRules()),
                    List.of(),
                    100)),
            List.of());
    return entry;
  }

  static String idOf(int number) {
    return String.format(Locale.ROOT, "11111111-2222-3333-4444-%012d", number);
  }

  static Submission publication(
      ScoreEntry entry, int number, SubmissionState state, @Nullable LocalDate sent) {
    return new Submission(
        entry.runId(),
        entry.board(),
        entry.value(),
        idOf(number),
        "a".repeat(64),
        state,
        sent,
        /* reason= */ null);
  }

  /** A result that was sent on the given day. */
  ScoreEntry published(
      int number, int value, SubmissionState state, ScoreBoard board, LocalDate sent) {
    ScoreEntry entry = reached(board, number, value);
    scores.list().getSubmissions().keep(publication(entry, number, state, sent));
    scores.save();
    return entry;
  }

  ScoreEntry published(int number, int value, SubmissionState state) {
    return published(number, value, state, TEN_YEARS, TODAY);
  }

  void refresh() {
    shared.refresh().toCompletableFuture().join();
  }

  /** The publications as the file has them. */
  List<Submission> written() {
    return new ScoreFile(folder, CLOCK).read().getSubmissions().all();
  }

  String sentence(ScoreEntry entry) {
    return shared.detail(entry).map(OnlineNote::sentence).orElseThrow();
  }
}
