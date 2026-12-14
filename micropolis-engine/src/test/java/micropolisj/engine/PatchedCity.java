package micropolisj.engine;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

/** Saves a town, overwrites some bytes of the file and loads it again. */
final class PatchedCity {

  /** Start of the miscellaneous values, see docs/SAVE_FORMAT.md. */
  static final int MISC_OFFSET = 0x0B40;

  private PatchedCity() {}

  static Micropolis withShort(Path dir, int offset, short value) throws IOException {
    return with(dir, offset, ByteBuffer.allocate(2).putShort(value).array());
  }

  static Micropolis with(Path dir, int offset, byte[] bytes) throws IOException {
    File file = dir.resolve("patched.cty").toFile();
    TestTown.town(1).save(file);
    byte[] data = Files.readAllBytes(file.toPath());
    System.arraycopy(bytes, 0, data, offset, bytes.length);
    Files.write(file.toPath(), data);
    Micropolis loaded = new Micropolis(new Random(1));
    loaded.load(file);
    return loaded;
  }
}
