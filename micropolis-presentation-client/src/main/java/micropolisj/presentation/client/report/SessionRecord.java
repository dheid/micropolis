package micropolisj.presentation.client.report;

import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;
import lombok.Getter;

/**
 * What the game remembers while it runs, so that the report of a problem need not ask the player
 * for it. It stays in memory and leaves the computer only in a report the player sends.
 */
public final class SessionRecord {

  private static final int ACTIONS = 40;
  private static final int LOG_ENTRIES = 10;

  private final InstantSource clock;
  private final Instant start;

  /** What the player did: tools with their tile and the keys of menu items, no names of files. */
  @Getter private final Journal actions = new Journal(ACTIONS);

  /** The warnings and errors of the log. */
  @Getter private final Journal log = new Journal(LOG_ENTRIES);

  public SessionRecord(InstantSource clock) {
    this.clock = clock;
    start = clock.instant();
  }

  /** How long the game has been running. */
  Duration age() {
    return Duration.between(start, clock.instant());
  }
}
