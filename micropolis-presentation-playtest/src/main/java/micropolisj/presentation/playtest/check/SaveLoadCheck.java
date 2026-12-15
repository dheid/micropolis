package micropolisj.presentation.playtest.check;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import micropolisj.gameplay.City;

/** Whether a saved city is the same after loading it, which its save file tells. */
final class SaveLoadCheck {

  private SaveLoadCheck() {}

  static List<Observation> inspect(InspectedCity city) {
    byte[] saved = city.saved().get();
    try {
      return Arrays.equals(saved, reload(saved))
          ? List.of()
          : List.of(
              Observation.ofCity(
                  Check.SAVE_AND_LOAD, "UNEQUAL", "the loaded city differs from the saved one"));
    } catch (IOException e) {
      return List.of(Observation.ofCity(Check.SAVE_AND_LOAD, "UNLOADABLE", e.toString()));
    }
  }

  private static byte[] reload(byte[] saved) throws IOException {
    Path file = Files.createTempFile("playtest", ".cty");
    try {
      Files.write(file, saved);
      // the city is only read, so no chance is ever drawn
      City loaded = new City(new Random(0));
      loaded.getStorage().open(file);
      return loaded.getStorage().toBytes();
    } finally {
      Files.delete(file);
    }
  }
}
