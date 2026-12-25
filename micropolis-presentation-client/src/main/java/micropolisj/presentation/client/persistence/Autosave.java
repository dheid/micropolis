package micropolisj.presentation.client.persistence;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import micropolisj.gameplay.CityStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Saves the city every few minutes while it changes. It has no timer of its own, so a paused or
 * idle game causes no work.
 */
public final class Autosave {
  private static final Duration INTERVAL = Duration.ofMinutes(5);
  private static final Logger LOG = LoggerFactory.getLogger(Autosave.class);

  private final Supplier<AutosaveFolder> folder;
  private final InstantSource clock;
  private final Executor writer;
  private final Supplier<CityStorage> city;
  private final Supplier<KeptTimeline> timeline;
  private final Supplier<Runnable> written;
  private final BooleanSupplier enabled;
  private Instant savedAt;

  /**
   * @param writer runs the file access away from the user interface, one task after the other
   * @param written gives what the writer runs once the city, as it is now, is written
   */
  public Autosave(
      Supplier<AutosaveFolder> folder,
      InstantSource clock,
      Executor writer,
      Supplier<CityStorage> city,
      Supplier<KeptTimeline> timeline,
      Supplier<Runnable> written,
      BooleanSupplier enabled) {
    this.folder = folder;
    this.clock = clock;
    this.writer = writer;
    this.city = city;
    this.timeline = timeline;
    this.written = written;
    this.enabled = enabled;
    this.savedAt = clock.instant();
  }

  /** The player or the simulation changed the city. */
  public void cityChanged() {
    Instant now = clock.instant();
    if (!enabled.getAsBoolean() || Duration.between(savedAt, now).compareTo(INTERVAL) < 0) {
      return;
    }
    savedAt = now;
    byte[] bytes = city.get().toBytes();
    KeptTimeline moments = timeline.get();
    Runnable seen = written.get();
    AutosaveFolder target = folder.get();
    writer.execute(() -> write(target, bytes, moments, seen));
  }

  /** Another city is played, which gets a full interval before its first autosave. */
  public void restart() {
    savedAt = clock.instant();
  }

  public boolean hasSaves() {
    return !folder.get().isEmpty();
  }

  public Path directory() {
    return folder.get().getDirectory();
  }

  private static void write(
      AutosaveFolder target, byte[] bytes, KeptTimeline moments, Runnable seen) {
    try {
      target.write(bytes, moments);
      seen.run();
    } catch (IOException e) {
      Path directory = target.getDirectory();
      LOG.warn("Cannot autosave to {}", directory, e);
    }
  }
}
