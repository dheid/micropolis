package micropolisj.gameplay;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import micropolisj.gameplay.persistence.AtomicFile;

/** Saves a town, overwrites some bytes of the file and loads it again. */
final class PatchedCity {

  /** Start of the miscellaneous values, see docs/SAVE_FORMAT.md. */
  static final int MISC_OFFSET = 0x0B40;

  private PatchedCity() {}

  static City withShort(Path dir, int offset, short value) throws IOException {
    return with(dir, offset, ByteBuffer.allocate(2).putShort(value).array());
  }

  static City with(Path dir, int offset, byte[] bytes) throws IOException {
    Path file = dir.resolve("patched.cty");
    AtomicFile.write(file, TownFixture.town(1).getStorage()::save);
    byte[] data = Files.readAllBytes(file);
    System.arraycopy(bytes, 0, data, offset, bytes.length);
    Files.write(file, data);
    City loaded = new City(new Random(1));
    loaded.getStorage().open(new ByteArrayInputStream(Files.readAllBytes(file)));
    return loaded;
  }
}
