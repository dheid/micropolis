package micropolisj.gameplay.checkpoint;

import com.google.common.primitives.ImmutableIntArray;
import java.io.DataInput;
import java.io.EOFException;
import java.io.IOException;
import micropolisj.gameplay.persistence.CityFileFormatException;
import micropolisj.gameplay.persistence.CityRecord;
import micropolisj.gameplay.persistence.CityRecordBytes;
import micropolisj.gameplay.state.StateLayout;

/** A checkpoint as a file keeps it, before it is known whether a city can be restored from it. */
record UnrestoredCheckpoint(long randomSeed, CityRecord values, ImmutableIntArray state) {

  /** More than the values of any city take. */
  private static final int MAX_VALUES_LENGTH = 65_536;

  /** More numbers than the state of any city takes; a city of this size takes about 57,000. */
  private static final int MAX_STATE_LENGTH = 200_000;

  /**
   * Reads what follows the layout.
   *
   * @throws CityFileFormatException if it is cut off or a length is out of range
   */
  static UnrestoredCheckpoint read(DataInput in) throws IOException {
    try {
      long seed = in.readLong();
      byte[] values = new byte[length(in, MAX_VALUES_LENGTH)];
      in.readFully(values);
      int[] state = new int[length(in, MAX_STATE_LENGTH)];
      for (int i = 0; i < state.length; i++) {
        state[i] = in.readInt();
      }
      return new UnrestoredCheckpoint(
          seed, CityRecordBytes.read(values), ImmutableIntArray.copyOf(state));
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

  /** The checkpoint, if its state has this layout. */
  CityCheckpoint withLayout(StateLayout layout) {
    return new CityCheckpoint(randomSeed, values, layout, state);
  }
}
