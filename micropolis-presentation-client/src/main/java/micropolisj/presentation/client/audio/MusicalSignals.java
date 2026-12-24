package micropolisj.presentation.client.audio;

import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;
import java.util.function.Consumer;
import lombok.RequiredArgsConstructor;

/**
 * Lets the musical signals of the news be heard one at a time, each to its end and without the
 * sound of a reached goal, and lowers the music below them. It counts real time, because a fast
 * city passes a year while one plays.
 */
@RequiredArgsConstructor
final class MusicalSignals {
  /** Lowers the music for so long; it comes back by itself. */
  private final Consumer<Duration> musicLowering;

  private final InstantSource clock;

  // when the latest signal began and when its reverb is over
  private Instant start = Instant.MIN;
  private Instant end = Instant.MIN;

  /** Whether the signal can be heard now without spoiling a musical one that still plays. */
  boolean hasRoomFor(MessageSignal signal) {
    return !signal.clashesWithMusicalSignal() || !isPlaying();
  }

  /** The sound of the signal is heard from now on. */
  void started(MessageSignal signal) {
    if (signal.isMusical()) {
      start = clock.instant();
      end = start.plus(signal.wholeLength());
      musicLowering.accept(signal.musicalPart());
    }
  }

  private boolean isPlaying() {
    Instant now = clock.instant();
    // a clock that was set back must not silence the signals until it has caught up
    return !now.isBefore(start) && now.isBefore(end);
  }
}
