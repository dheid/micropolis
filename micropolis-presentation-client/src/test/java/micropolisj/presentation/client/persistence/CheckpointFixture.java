package micropolisj.presentation.client.persistence;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.gameplay.City;

/** A checkpoint of a city in a folder, whose writes the test finishes when it wants. */
@Getter(AccessLevel.PACKAGE)
final class CheckpointFixture {
  private final MutableClock clock = new MutableClock();
  private final List<Runnable> writes = new ArrayList<>();
  private final AtomicReference<City> city = new AtomicReference<>(new City(new Random(1)));
  private final Path folder;
  private boolean enabled = true;
  private final Checkpoint checkpoint;

  CheckpointFixture(Path dir) {
    folder = dir.resolve("kept");
    checkpoint =
        new Checkpoint(
            () -> folder, clock, writes::add, () -> city.get().getStorage(), () -> enabled);
  }

  Path file() {
    return folder.resolve("checkpoint.cty");
  }

  void switchOff() {
    enabled = false;
  }

  void playAnotherCity() {
    city.set(new City(new Random(2)));
  }

  void finishWrites() {
    writes.forEach(Runnable::run);
    writes.clear();
  }
}
