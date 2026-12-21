package micropolisj.presentation.client.history;

import com.google.common.hash.Hashing;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Optional;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;
import java.util.zip.ZipException;
import micropolisj.gameplay.checkpoint.CheckpointCodec;
import micropolisj.gameplay.persistence.AtomicFile;
import micropolisj.gameplay.persistence.CityFileFormatException;

/**
 * The file next to a city file that keeps its timeline, as {@code docs/SAVE_FORMAT.md} describes
 * it. It names the city it belongs to, so that the timeline of one city never shows up in another
 * one that was saved under the same name.
 */
public final class TimelineFile {

  private static final int SIGNATURE = 0x4D50_4853; // "MPHS"

  /** The first format, whose checkpoints do not name the layout of their state. */
  private static final int FIRST_FORMAT_VERSION = 1;

  private static final int FORMAT_VERSION = 2;

  private static final int DIGEST_LENGTH = 32;

  private TimelineFile() {}

  /**
   * Writes the timeline; a failure leaves an existing file as it was.
   *
   * @param city the bytes of the city file the timeline belongs to
   */
  public static void write(CityTimeline timeline, byte[] city, Path file) throws IOException {
    AtomicFile.write(file, out -> writeTo(timeline, city, out));
  }

  /**
   * Reads the timeline of a city, if the file exists and belongs to it.
   *
   * @throws CityFileFormatException if the file is damaged or from a newer game
   */
  public static Optional<CityTimeline> read(byte[] city, Path file) throws IOException {
    try (InputStream source = Files.newInputStream(file);
        DataInputStream header = new DataInputStream(source)) {
      int signature = header.readInt();
      int version = header.readUnsignedShort();
      if (signature != SIGNATURE || version < FIRST_FORMAT_VERSION || version > FORMAT_VERSION) {
        throw new CityFileFormatException("Not a timeline this game can read: " + file);
      }
      byte[] digest = new byte[DIGEST_LENGTH];
      header.readFully(digest);
      if (!Arrays.equals(digest, digestOf(city))) {
        return Optional.empty();
      }
      try (DataInputStream in = new DataInputStream(new InflaterInputStream(source))) {
        return Optional.of(TimelineCodec.read(in, checkpointsOf(version)));
      }
    } catch (NoSuchFileException e) {
      return Optional.empty();
    } catch (EOFException | ZipException e) {
      throw new CityFileFormatException("The timeline is damaged: " + file, e);
    }
  }

  private static CheckpointReading checkpointsOf(int version) {
    return version == FIRST_FORMAT_VERSION
        ? CheckpointCodec::readWithoutLayout
        : CheckpointCodec::read;
  }

  private static void writeTo(CityTimeline timeline, byte[] city, OutputStream target)
      throws IOException {
    DataOutputStream header = new DataOutputStream(target);
    header.writeInt(SIGNATURE);
    header.writeShort(FORMAT_VERSION);
    header.write(digestOf(city));
    ByteArrayOutputStream compressed = new ByteArrayOutputStream();
    try (DataOutputStream out = new DataOutputStream(new DeflaterOutputStream(compressed))) {
      TimelineCodec.write(timeline, out);
    }
    compressed.writeTo(header);
    header.flush();
  }

  private static byte[] digestOf(byte[] city) {
    return Hashing.sha256().hashBytes(city).asBytes();
  }
}
