package micropolisj.gameplay.move;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.LongSupplier;
import org.jspecify.annotations.Nullable;

/**
 * The moves of a run in their order, each dated with the frames of the simulation since the one
 * before, so that a replay knows how far to run between them and where to end. A log that can no
 * longer be replayed is closed and keeps only the reason.
 */
public final class MoveLog {

  /** The most moves a log keeps; one more closes it. */
  public static final int MAX_MOVES = 200_000;

  private final LongSupplier frames;
  private List<LoggedMove> moves;
  private long lastMoveFrame;
  private @Nullable CloseReason closeReason;

  /**
   * Creates a log that begins now.
   *
   * @param frames the frames of the city the moves are made in
   */
  public MoveLog(LongSupplier frames) {
    this(frames, List.of(), 0);
  }

  /**
   * Continues the log of a saved run in a city that counts its frames anew.
   *
   * @param frames the frames of the city the moves are made in from now on
   * @param earlier the moves made until the run was saved
   * @param framesAfter the frames the simulation ran after the last of them until then
   */
  public MoveLog(LongSupplier frames, List<LoggedMove> earlier, long framesAfter) {
    checkArgument(earlier.size() <= MAX_MOVES, "too many moves: %s", earlier.size());
    checkArgument(framesAfter >= 0, "negative frames: %s", framesAfter);
    this.frames = checkNotNull(frames);
    moves = new ArrayList<>(earlier);
    lastMoveFrame = frames.getAsLong() - framesAfter;
  }

  /** Adds a move made in the current frame; a closed log ignores it. */
  public void note(PlayerMove move) {
    if (closeReason != null) {
      return;
    }
    if (moves.size() == MAX_MOVES) {
      close(CloseReason.TOO_LONG);
      return;
    }
    long now = frames.getAsLong();
    moves.add(new LoggedMove(now - lastMoveFrame, move));
    lastMoveFrame = now;
  }

  /** Gives up the moves, because they no longer lead to the city; the first reason stays. */
  public void close(CloseReason reason) {
    checkNotNull(reason);
    if (closeReason == null) {
      closeReason = reason;
      // a new list, because clearing one keeps its room
      moves = new ArrayList<>();
    }
  }

  /** Why the run can no longer be replayed, empty while it can. */
  public Optional<CloseReason> getCloseReason() {
    return Optional.ofNullable(closeReason);
  }

  /** A copy of the moves so far, the first one first. */
  public List<LoggedMove> getMoves() {
    return List.copyOf(moves);
  }

  /** The frames since the last move, or since the log began if there is none. */
  public long getFramesSinceLastMove() {
    return frames.getAsLong() - lastMoveFrame;
  }

  /** The frames of the whole run until now; a closed log has none. */
  public long getTotalFrames() {
    if (closeReason != null) {
      return 0;
    }
    return moves.stream().mapToLong(LoggedMove::framesSince).sum() + getFramesSinceLastMove();
  }
}
