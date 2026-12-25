package micropolisj.gameplay.replay;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;
import micropolisj.gameplay.persistence.CityFileFormatException;

/** Compression with DEFLATE in the zlib format, with a limit for what unpacking may give. */
final class Packing {

  private Packing() {}

  static byte[] pack(byte[] content) {
    ByteArrayOutputStream packed = new ByteArrayOutputStream();
    try (OutputStream out = new DeflaterOutputStream(packed)) {
      out.write(content);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    return packed.toByteArray();
  }

  /** Stops as soon as unpacking gives more than the limit. */
  static byte[] unpack(byte[] packed, int limit) throws CityFileFormatException {
    byte[] content;
    try (InputStream in = new InflaterInputStream(new ByteArrayInputStream(packed))) {
      content = in.readNBytes(limit + 1);
    } catch (IOException e) {
      throw new CityFileFormatException("The moves are damaged", e);
    }
    if (content.length > limit) {
      throw new CityFileFormatException("The moves unpack to more than " + limit + " bytes");
    }
    return content;
  }
}
