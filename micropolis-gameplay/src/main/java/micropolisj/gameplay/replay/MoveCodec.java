package micropolisj.gameplay.replay;

import static com.google.common.base.Preconditions.checkNotNull;

import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import micropolisj.gameplay.persistence.CityFileFormatException;

/**
 * The bytes of a {@link SavedRun}, as they are kept beside a city file and as a submitted run
 * consists of; {@code docs/SAVE_FORMAT.md} describes them. They hold no name, path or time of day.
 * Reading is strict, because such bytes may come from anyone: nothing is taken that the game would
 * not write itself, and no size is believed before it is checked.
 */
public final class MoveCodec {

  /** The most bytes of a written run; a longer one is neither written nor read. */
  public static final int MAX_BYTES = 1 << 20;

  /** The most bytes of a written run once it is unpacked. */
  static final int MAX_UNPACKED_BYTES = 10 << 20;

  private MoveCodec() {}

  /**
   * The bytes of the run.
   *
   * @throws CityFileFormatException if the run is one that reading would refuse, because it is too
   *     long or too large or holds a move that no player can make
   */
  public static byte[] encode(SavedRun saved) throws CityFileFormatException {
    checkPossible(saved.run());
    byte[] content = RunWriting.bytesOf(saved);
    checkSize(content.length, MAX_UNPACKED_BYTES);
    byte[] packed = Packing.pack(content);
    checkSize(packed.length, MAX_BYTES);
    return packed;
  }

  /**
   * The run of the bytes.
   *
   * @throws CityFileFormatException if they are damaged, too large or from a later game
   */
  public static SavedRun decode(byte[] bytes) throws CityFileFormatException {
    checkNotNull(bytes);
    checkSize(bytes.length, MAX_BYTES);
    ByteBuffer content = ByteBuffer.wrap(Packing.unpack(bytes, MAX_UNPACKED_BYTES));
    SavedRun saved;
    try {
      saved = new RunReading(content).savedRun();
    } catch (BufferUnderflowException e) {
      throw new CityFileFormatException("The moves end too early", e);
    } catch (IllegalArgumentException e) {
      throw new CityFileFormatException("The moves hold an impossible value", e);
    }
    if (content.hasRemaining()) {
      throw new CityFileFormatException("Something follows the last move");
    }
    checkPossible(saved.run());
    return saved;
  }

  private static void checkSize(int size, int limit) throws CityFileFormatException {
    if (size > limit) {
      throw new CityFileFormatException("The moves are larger than " + limit + " bytes");
    }
  }

  private static void checkPossible(RunRecord run) throws CityFileFormatException {
    try {
      MoveChecks.check(run);
    } catch (ReplayException e) {
      throw new CityFileFormatException("No game plays these moves: " + e.getMessage(), e);
    }
  }
}
