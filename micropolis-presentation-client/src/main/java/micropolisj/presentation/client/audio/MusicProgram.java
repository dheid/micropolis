package micropolisj.presentation.client.audio;

import java.net.URL;
import java.time.Clock;
import java.time.Duration;
import java.util.Optional;
import java.util.random.RandomGenerator;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

/** What was heard and what comes next. */
final class MusicProgram {
  private static final int FEWEST_UNBROKEN = 2;
  private static final int UNBROKEN_CHOICES = 2;

  private final MusicRepertoire repertoire;
  private final MusicSelection selection;
  private final MusicMemory memory = new MusicMemory();
  private final Clock clock;
  private final RandomGenerator random;

  /** The piece chosen last. */
  @Getter private Optional<NextPiece> planned = Optional.empty();

  private @Nullable MusicSituation plannedFor;

  MusicProgram(MusicRepertoire repertoire, Clock clock, RandomGenerator random) {
    this.repertoire = repertoire;
    this.selection = new MusicSelection(repertoire);
    this.clock = clock;
    this.random = random;
  }

  URL fileOf(String piece) {
    return repertoire.fileOf(piece);
  }

  /**
   * Whether there is nothing to play and no use in waiting: the modern mode may have a piece later,
   * when the city or the time of day has changed, the others have one now or never.
   */
  boolean hasNothingFor(Soundtrack soundtrack) {
    return switch (soundtrack) {
      case SILENCE -> true;
      case START -> repertoire.startPieces().isEmpty();
      case CLASSIC -> repertoire.classicPieces().isEmpty();
      case MODERN -> false;
    };
  }

  /** Chooses the next piece, or none if there is none for the situation. */
  Optional<NextPiece> plan(MusicSituation situation) {
    plannedFor = situation;
    planned =
        selection.next(
            situation,
            memory.history(),
            clock.instant(),
            new MusicDraw(random.nextDouble(), random.nextDouble()));
    return planned;
  }

  /** The piece chosen last if it was chosen for this situation, otherwise none. */
  Optional<NextPiece> stillFitting(MusicSituation situation) {
    return planned.filter(next -> situation.equals(plannedFor));
  }

  /** A piece ends, or ended, after the given time from now. */
  void ended(String piece, Duration fromNow) {
    memory.ended(piece, clock.instant().plus(fromNow));
  }

  /** A silence is over; the next one is due after two or three pieces. */
  void rested() {
    memory.rested(FEWEST_UNBROKEN + random.nextInt(UNBROKEN_CHOICES));
  }
}
