package micropolisj.presentation.client.score.publishing;

import com.google.common.io.ByteSource;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import micropolisj.gameplay.replay.MoveCodec;
import micropolisj.gameplay.run.RunAid;
import micropolisj.presentation.client.score.RunFacts;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.keeping.KeptRecord;

/** Why nothing of a result is sent. */
public enum NotSent implements PublishOutcome, Packing {
  /** The city uses mods that change the simulation. */
  MODS,

  /** The result used an aid. */
  AIDED,

  /** The moves of the run could no longer be replayed when the result was reached. */
  LOG_CLOSED,

  /** No record of the run was kept. */
  NO_RECORD,

  /** This game is no release, so the server takes nothing from it. */
  NO_RELEASE,

  /** The record is larger than the server takes. */
  TOO_LARGE,

  /** The deletion key could not be written to disk, so nothing was sent. */
  NOT_SAVED;

  /** The versions that the server takes, those of releases. */
  private static final Pattern RELEASE =
      Pattern.compile("(?:(?:0|[1-9][0-9]{0,3})\\.){2}(?:0|[1-9][0-9]{0,3})");

  /** Why the result cannot be published, empty if it can. */
  public static Optional<NotSent> reasonFor(
      ScoreEntry entry, KeptRecord record, String gameVersion) {
    RunFacts facts = entry.facts();
    Set<RunAid> aids = facts == null ? null : facts.aids();
    if (aids != null && aids.contains(RunAid.MODS)) {
      return Optional.of(MODS);
    }
    if (entry.board().aided()) {
      return Optional.of(AIDED);
    }
    if (!RELEASE.matcher(gameVersion).matches()) {
      return Optional.of(NO_RELEASE);
    }
    return reasonForRecord(record);
  }

  private static Optional<NotSent> reasonForRecord(KeptRecord record) {
    if (record.logClosed()) {
      return Optional.of(LOG_CLOSED);
    }
    ByteSource moves = record.moves();
    if (moves == null) {
      return Optional.of(NO_RECORD);
    }
    boolean fits = moves.sizeIfKnown().or(0L) <= MoveCodec.MAX_BYTES;
    return fits ? Optional.empty() : Optional.of(TOO_LARGE);
  }
}
