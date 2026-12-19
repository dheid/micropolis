package micropolisj.presentation.client.menu;

import java.nio.file.Path;
import java.time.InstantSource;
import java.util.Random;
import java.util.function.Supplier;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityStorage;
import micropolisj.presentation.client.persistence.Checkpoint;
import micropolisj.presentation.client.persistence.CheckpointRestore;
import micropolisj.presentation.client.persistence.CityFiles;
import micropolisj.presentation.client.persistence.CityReader;
import micropolisj.presentation.client.persistence.SimulationPause;
import micropolisj.presentation.client.persistence.UnsavedChanges;
import micropolisj.presentation.client.prompt.UserPrompts;

/** The return to a checkpoint for the menu tests, which confirm it at once. */
final class CheckpointFixtures {
  private CheckpointFixtures() {}

  static CheckpointRestore restore(
      CityFiles files,
      Path folder,
      Supplier<CityStorage> city,
      UserPrompts prompts,
      SimulationPause simulation,
      UnsavedChanges changes) {
    return new CheckpointRestore(
        files,
        new Checkpoint(() -> folder, InstantSource.system(), Runnable::run, city, () -> true),
        new CityReader(() -> new City(new Random(3))),
        prompts,
        new AlwaysConfirmed(),
        simulation,
        changes);
  }
}
