package micropolisj.gameplay.checkpoint;

import com.google.common.primitives.ImmutableIntArray;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.EOFException;
import java.io.IOException;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.persistence.CityFileFormatException;
import micropolisj.gameplay.persistence.CityRecordBytes;

/** The bytes of a checkpoint, for files that keep them. */
public final class CheckpointCodec {

  /** More than the values of any city take. */
  private static final int MAX_VALUES_LENGTH = 65_536;

  /** More numbers than the state of any city takes; a city of this size takes about 57,000. */
  private static final int MAX_STATE_LENGTH = 200_000;

  private CheckpointCodec() {}

  public static void write(CityCheckpoint checkpoint, DataOutput out) throws IOException {
    out.writeLong(checkpoint.randomSeed());
    byte[] values = CityRecordBytes.write(checkpoint.values());
    out.writeInt(values.length);
    out.write(values);
    out.writeInt(checkpoint.state().length());
    for (int i = 0; i < checkpoint.state().length(); i++) {
      out.writeInt(checkpoint.state().get(i));
    }
  }

  /**
   * Reads a checkpoint and makes sure that a city can be restored from it, because files are
   * untrusted.
   *
   * @throws CityFileFormatException if it is damaged
   */
  public static CityCheckpoint read(DataInput in) throws IOException {
    try {
      long seed = in.readLong();
      byte[] values = new byte[length(in, MAX_VALUES_LENGTH)];
      in.readFully(values);
      int[] state = new int[length(in, MAX_STATE_LENGTH)];
      for (int i = 0; i < state.length; i++) {
        state[i] = in.readInt();
      }
      return restorable(
          new CityCheckpoint(seed, CityRecordBytes.read(values), ImmutableIntArray.copyOf(state)));
    } catch (EOFException e) {
      throw new CityFileFormatException("A checkpoint is cut off", e);
    }
  }

  private static int length(DataInput in, int limit) throws IOException {
    int length = in.readInt();
    if (length < 0 || length > limit) {
      throw new CityFileFormatException("No checkpoint has a part of length " + length);
    }
    return length;
  }

  /** Restores a city that is thrown away, so that a damaged state fails now and not in the game. */
  private static CityCheckpoint restorable(CityCheckpoint checkpoint)
      throws CityFileFormatException {
    try {
      new City(new Random(0)).getStorage().getCheckpoints().restore(checkpoint);
    } catch (IllegalArgumentException | IllegalStateException e) {
      throw new CityFileFormatException("The state of a checkpoint is damaged", e);
    }
    return checkpoint;
  }
}
