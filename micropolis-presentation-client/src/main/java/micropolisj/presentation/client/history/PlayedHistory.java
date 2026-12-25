package micropolisj.presentation.client.history;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.gameplay.move.PlayerMove;
import micropolisj.presentation.client.persistence.KeptTimeline;
import micropolisj.presentation.client.persistence.TimelineStore;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The timeline of whichever city is being played, kept in a file next to its city file. */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class PlayedHistory implements TimelineStore {

  private static final Logger LOG = LoggerFactory.getLogger(PlayedHistory.class);

  /** Ends the name of a timeline file that was set aside because it could not be read. */
  private static final String UNREADABLE = ".unreadable";

  private final Supplier<City> city;
  private final BooleanSupplier enabled;

  /** Is told of every capture of the played city, which a replay has to repeat. */
  private final Consumer<PlayerMove> notes;

  private WeakReference<@Nullable City> keptCity = new WeakReference<>(null);
  private @Nullable TimeTravel kept;

  /** The time travel of the city that is played now; another city starts with an empty one. */
  public TimeTravel travel() {
    City played = city.get();
    TimeTravel current = kept;
    if (current == null || !played.equals(keptCity.get())) {
      current = travelOf(played, new CityTimeline());
    }
    return current;
  }

  public void stepped() {
    if (enabled.getAsBoolean()) {
      travel().stepped();
    }
  }

  public void disasterStarting() {
    if (enabled.getAsBoolean()) {
      travel().disasterStarting();
    }
  }

  /**
   * Keeps the timeline of the city that was just saved. A failure is only logged, because the city
   * itself is saved.
   */
  @Override
  public KeptTimeline snapshot() {
    CityTimeline timeline = travel().getTimeline().copy();
    return cityFile -> keep(timeline, cityFile);
  }

  @Override
  public void saved(Path cityFile) {
    snapshot().keepNextTo(cityFile);
  }

  private static void keep(CityTimeline timeline, Path cityFile) {
    Path file = KeptTimeline.fileOf(cityFile);
    try {
      if (timeline.isEmpty()) {
        Files.deleteIfExists(file);
      } else {
        TimelineFile.write(timeline, Files.readAllBytes(cityFile), file);
      }
    } catch (IOException e) {
      LOG.warn("Cannot keep the timeline in {}", file, e);
    }
  }

  /** Takes up the timeline of the city that was just opened from the file, if there is one. */
  @Override
  public void opened(Path cityFile) {
    Path file = KeptTimeline.fileOf(cityFile);
    try {
      TimelineFile.read(Files.readAllBytes(cityFile), file)
          .ifPresent(timeline -> travelOf(city.get(), timeline));
    } catch (IOException e) {
      LOG.warn("Cannot read the timeline in {}", file, e);
      setAside(file);
    }
  }

  /**
   * Moves a timeline file that this game cannot read out of the way, because the next save would
   * replace it: a newer game may still read it.
   */
  private static void setAside(Path file) {
    if (!Files.exists(file)) {
      return;
    }
    String name = file.getFileName() + UNREADABLE;
    Path kept = file.resolveSibling(name);
    for (int number = 2; Files.exists(kept, LinkOption.NOFOLLOW_LINKS); number++) {
      kept = file.resolveSibling(name + "-" + number);
    }
    try {
      Files.move(file, kept);
      LOG.warn("Kept the timeline that cannot be read as {}", kept);
    } catch (IOException e) {
      LOG.warn("Cannot keep the timeline that cannot be read as {}", kept, e);
    }
  }

  private TimeTravel travelOf(City played, CityTimeline timeline) {
    TimeTravel travel =
        new TimeTravel(
            played.getStorage().getCheckpoints(),
            played.getSimulation().time(),
            played.getPopulation(),
            notes,
            timeline);
    keptCity = new WeakReference<>(played);
    kept = travel;
    return travel;
  }
}
