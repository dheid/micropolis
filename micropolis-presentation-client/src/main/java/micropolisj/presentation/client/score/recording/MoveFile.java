package micropolisj.presentation.client.score.recording;

import com.google.common.hash.Hashing;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Optional;
import micropolisj.gameplay.persistence.AtomicFile;
import micropolisj.gameplay.persistence.CityFileFormatException;
import micropolisj.gameplay.replay.MoveCodec;
import micropolisj.gameplay.replay.SavedRun;

/**
 * The file next to a city file that keeps the moves of its run, as {@code docs/SAVE_FORMAT.md}
 * describes it. It names the city file it belongs to by its hash, so that the moves of one city
 * never count for another one.
 */
public final class MoveFile {

  private static final int SIGNATURE = 0x4D50_4D56; // "MPMV"

  private static final int FORMAT_VERSION = 1;

  private static final int DIGEST_LENGTH = 32;

  private MoveFile() {}

  /**
   * Writes the run; a failure leaves an existing file as it was.
   *
   * @param city the bytes of the city file the moves belong to
   */
  public static void write(SavedRun saved, byte[] city, Path file) throws IOException {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    try (DataOutputStream out = new DataOutputStream(bytes)) {
      out.writeInt(SIGNATURE);
      out.writeShort(FORMAT_VERSION);
      out.write(digestOf(city));
      out.write(MoveCodec.encode(saved));
    }
    AtomicFile.write(file, bytes::writeTo);
  }

  /**
   * Reads the run of a city, if the file exists and belongs to it.
   *
   * @throws CityFileFormatException if the file is damaged, too large or from a later game
   */
  public static Optional<SavedRun> read(byte[] city, Path file) throws IOException {
    try (InputStream source = Files.newInputStream(file);
        DataInputStream header = new DataInputStream(source)) {
      int signature = header.readInt();
      int version = header.readUnsignedShort();
      if (signature != SIGNATURE || version != FORMAT_VERSION) {
        throw new CityFileFormatException("Not moves this game can read: " + file);
      }
      byte[] digest = new byte[DIGEST_LENGTH];
      header.readFully(digest);
      if (!Arrays.equals(digest, digestOf(city))) {
        return Optional.empty();
      }
      // one more than allowed, which the codec refuses
      return Optional.of(MoveCodec.decode(header.readNBytes(MoveCodec.MAX_BYTES + 1)));
    } catch (NoSuchFileException e) {
      return Optional.empty();
    } catch (EOFException e) {
      throw new CityFileFormatException("The moves are damaged: " + file, e);
    }
  }

  private static byte[] digestOf(byte[] city) {
    return Hashing.sha256().hashBytes(city).asBytes();
  }
}
