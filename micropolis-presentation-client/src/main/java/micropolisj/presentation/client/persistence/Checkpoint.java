package micropolisj.presentation.client.persistence;

import java.io.File;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;
import java.util.Properties;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CityStorage;
import micropolisj.gameplay.persistence.AtomicFile;
import micropolisj.gameplay.persistence.CityFileCodec;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Keeps the city as it is just before a disaster, in a file of its own that neither the autosave
 * rotation nor the player's saves touch, so that the player can return to it. Disasters that follow
 * within {@value #STREAK_MINUTES} minutes in the same city keep the first checkpoint, because the
 * state before the first one is the one worth returning to.
 */
@RequiredArgsConstructor
public final class Checkpoint {
  private static final int STREAK_MINUTES = 3;
  private static final Duration STREAK = Duration.ofMinutes(STREAK_MINUTES);
  private static final Logger LOG = LoggerFactory.getLogger(Checkpoint.class);

  private final Supplier<Path> folder;
  private final InstantSource clock;

  /** Runs the file access away from the user interface, one task after the other. */
  private final Executor writer;

  private final Supplier<CityStorage> city;
  private final BooleanSupplier enabled;
  private @Nullable Instant keptAt;
  private WeakReference<@Nullable CityStorage> keptCity = new WeakReference<>(null);

  /** The folder of the checkpoint of the player, in the folder of the game's own files. */
  public static Path folderOfPlayer(Properties system) {
    return PlayerFolder.find(system).resolve("checkpoint");
  }

  /** A disaster is about to change the city. */
  public void disasterStarting() {
    if (!enabled.getAsBoolean()) {
      return;
    }
    CityStorage storage = city.get();
    Instant now = clock.instant();
    if (isInStreak(storage, now)) {
      return;
    }
    keptAt = now;
    keptCity = new WeakReference<>(storage);
    byte[] bytes = storage.toBytes();
    Path target = folder.get();
    writer.execute(() -> write(target, bytes));
  }

  /** Whether a checkpoint is kept or being written. */
  public boolean exists() {
    return keptAt != null || Files.isRegularFile(file());
  }

  public File toFile() {
    return file().toFile();
  }

  private boolean isInStreak(CityStorage storage, Instant now) {
    return keptAt != null
        && storage.equals(keptCity.get())
        && Duration.between(keptAt, now).compareTo(STREAK) < 0;
  }

  private Path file() {
    return inFolder(folder.get());
  }

  private static Path inFolder(Path folder) {
    return folder.resolve("checkpoint." + CityFileCodec.EXTENSION);
  }

  private static void write(Path folder, byte[] bytes) {
    try {
      Files.createDirectories(folder);
      AtomicFile.write(inFolder(folder), out -> out.write(bytes));
    } catch (IOException e) {
      LOG.warn("Cannot keep a checkpoint in {}", folder, e);
    }
  }
}
