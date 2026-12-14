package micropolisj.gui.persistence;

import java.io.IOException;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import micropolisj.engine.CityStorage;
import micropolisj.engine.Micropolis;

/**
 * Saves the city every few minutes while it changes. It has no timer of its own, so a paused or
 * idle game causes no work.
 */
public final class Autosave {
  private static final Duration INTERVAL = Duration.ofMinutes(5);
  private static final Logger LOG = System.getLogger(Autosave.class.getName());

  private final Supplier<AutosaveFolder> folder;
  private final InstantSource clock;
  private final Executor writer;
  private final Supplier<Micropolis> city;
  private final BooleanSupplier enabled;
  private Instant savedAt;

  /**
   * @param writer runs the file access away from the user interface, one task after the other
   */
  public Autosave(
      Supplier<AutosaveFolder> folder,
      InstantSource clock,
      Executor writer,
      Supplier<Micropolis> city,
      BooleanSupplier enabled) {
    this.folder = folder;
    this.clock = clock;
    this.writer = writer;
    this.city = city;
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
    byte[] bytes = CityStorage.toBytes(city.get());
    AutosaveFolder target = folder.get();
    writer.execute(() -> write(target, bytes));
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

  private static void write(AutosaveFolder target, byte[] bytes) {
    try {
      target.write(bytes);
    } catch (IOException e) {
      LOG.log(Level.WARNING, "Cannot autosave to " + target.getDirectory(), e);
    }
  }
}
