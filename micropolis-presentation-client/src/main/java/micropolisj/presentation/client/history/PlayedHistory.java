package micropolisj.presentation.client.history;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.persistence.TimelineStore;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The timeline of whichever city is being played, kept in a file next to its city file. */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class PlayedHistory implements TimelineStore {

  private static final Logger LOG = LoggerFactory.getLogger(PlayedHistory.class);

  private final Supplier<City> city;
  private final BooleanSupplier enabled;
  private WeakReference<@Nullable City> keptCity = new WeakReference<>(null);
  private @Nullable TimeTravel kept;

  /** The file next to a city file that keeps its timeline. */
  public static Path timelineOf(Path cityFile) {
    return cityFile.resolveSibling(cityFile.getFileName() + ".history");
  }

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
  public void saved(Path cityFile) {
    Path file = timelineOf(cityFile);
    CityTimeline timeline = travel().getTimeline();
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
    Path file = timelineOf(cityFile);
    try {
      TimelineFile.read(Files.readAllBytes(cityFile), file)
          .ifPresent(timeline -> travelOf(city.get(), timeline));
    } catch (IOException e) {
      LOG.warn("Cannot read the timeline in {}", file, e);
    }
  }

  private TimeTravel travelOf(City played, CityTimeline timeline) {
    TimeTravel travel =
        new TimeTravel(
            played.getStorage().getCheckpoints(),
            played.getSimulation().time(),
            played.getPopulation(),
            timeline);
    keptCity = new WeakReference<>(played);
    kept = travel;
    return travel;
  }
}
