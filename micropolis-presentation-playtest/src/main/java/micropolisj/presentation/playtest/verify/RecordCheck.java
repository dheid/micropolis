package micropolisj.presentation.playtest.verify;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.persistence.CityFileFormatException;
import micropolisj.gameplay.replay.MoveCodec;
import micropolisj.gameplay.replay.ReplayException;
import micropolisj.gameplay.replay.ReplayProblem;
import micropolisj.gameplay.replay.ReplayResult;
import micropolisj.gameplay.replay.RunReplayer;
import micropolisj.gameplay.replay.SavedRun;
import micropolisj.gameplay.replay.SimulationVersion;
import micropolisj.presentation.client.scenario.ShippedScenario;
import micropolisj.presentation.client.score.online.RefusalReason;
import tools.jackson.core.JacksonException;

/** Checks one submitted run. */
@RequiredArgsConstructor
final class RecordCheck {

  /**
   * How long one record may take. Sixty years of the largest sample cities took less than four
   * seconds on one core, so an honest run has ten times the time it needs, while a flood of runs
   * that use all of it holds up the others for days instead of weeks.
   */
  private static final Duration LIMIT = Duration.ofSeconds(45);

  private final SubmissionFolder folder;

  private final Clock clock;

  /** When the whole check has to stop. */
  private final Instant end;

  private final RunReplayer replayer = new RunReplayer(ShippedScenario::shippedFile);

  /** The verdict of the run; empty if the time of the whole check ran out first. */
  Optional<Verdict> verdict(String id) {
    Instant ownEnd = clock.instant().plus(LIMIT);
    Optional<byte[]> json = folder.read(id, SubmissionFolder.JSON, Submission.MAX_BYTES);
    Optional<byte[]> moves = folder.read(id, SubmissionFolder.MOVES, MoveCodec.MAX_BYTES);
    if (json.isEmpty() || json.get().length > Submission.MAX_BYTES || moves.isEmpty()) {
      return refused(RefusalReason.DAMAGED);
    }
    if (moves.get().length > MoveCodec.MAX_BYTES) {
      return refused(RefusalReason.TOO_LONG);
    }
    return decoded(json.get(), moves.get(), ownEnd);
  }

  private Optional<Verdict> decoded(byte[] json, byte[] moves, Instant ownEnd) {
    Submission submission;
    SavedRun saved;
    try {
      submission = Submission.parse(json);
      saved = MoveCodec.decode(moves);
    } catch (JacksonException | IllegalArgumentException e) {
      return refused(RefusalReason.DAMAGED);
    } catch (CityFileFormatException e) {
      return refused(
          e.getCause() instanceof ReplayException refusal
              ? RefusalReason.from(refusal.getProblem())
              : RefusalReason.DAMAGED);
    }
    if (saved.simulation() != SimulationVersion.CURRENT) {
      return refused(RefusalReason.OTHER_VERSION);
    }
    // the lists take no aided results, so no replay is needed
    if (submission.board().aided()) {
      return refused(RefusalReason.AIDED);
    }
    return replayed(submission, saved, ownEnd);
  }

  private Optional<Verdict> replayed(Submission submission, SavedRun saved, Instant ownEnd) {
    RunWatcher watcher = new RunWatcher(clock);
    ReplayResult result;
    try {
      result = replayer.replay(saved.run(), () -> isOver(ownEnd), watcher);
    } catch (ReplayException e) {
      // a run that the end of the whole check stopped is tried again
      return e.getProblem() == ReplayProblem.STOPPED && ownEnd.isAfter(end)
          ? Optional.empty()
          : refused(RefusalReason.from(e.getProblem()));
    }
    LocalDate today = LocalDate.ofInstant(clock.instant(), ZoneOffset.UTC);
    return Optional.of(Judgement.judge(submission, saved.run(), result.run(), watcher, today));
  }

  private boolean isOver(Instant ownEnd) {
    Instant now = clock.instant();
    return !now.isBefore(ownEnd) || !now.isBefore(end);
  }

  private static Optional<Verdict> refused(RefusalReason reason) {
    return Optional.of(Verdict.refused(reason));
  }
}
