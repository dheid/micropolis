package micropolisj.gameplay.checkpoint;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.EOFException;
import java.io.IOException;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.persistence.CityFileFormatException;
import micropolisj.gameplay.persistence.CityRecordBytes;
import micropolisj.gameplay.state.StateLayout;

/**
 * The bytes of a checkpoint, for files that keep them: the number of the layout of its state (since
 * {@link StateLayout#VISITS}), then the seed, the values and the state.
 */
public final class CheckpointCodec {

  private CheckpointCodec() {}

  public static void write(CityCheckpoint checkpoint, DataOutput out) throws IOException {
    out.writeInt(checkpoint.layout().getNumber());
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
   * @throws CityFileFormatException if it is damaged or from a newer game
   */
  public static CityCheckpoint read(DataInput in) throws IOException {
    StateLayout layout = layout(in);
    return restorable(UnrestoredCheckpoint.read(in).withLayout(layout));
  }

  /**
   * Reads a checkpoint of the first timeline files, which do not say the layout of its state, in
   * the newest layout that fits.
   *
   * @throws CityFileFormatException if it is damaged
   */
  public static CityCheckpoint readWithoutLayout(DataInput in) throws IOException {
    UnrestoredCheckpoint read = UnrestoredCheckpoint.read(in);
    CityFileFormatException failure =
        new CityFileFormatException("The state of a checkpoint is damaged");
    for (StateLayout layout : StateLayout.UNNUMBERED) {
      try {
        return restorable(read.withLayout(layout));
      } catch (CityFileFormatException e) {
        failure.addSuppressed(e);
      }
    }
    throw failure;
  }

  private static StateLayout layout(DataInput in) throws IOException {
    int number;
    try {
      number = in.readInt();
    } catch (EOFException e) {
      throw new CityFileFormatException("A checkpoint is cut off", e);
    }
    return StateLayout.numbered(number)
        .orElseThrow(() -> new CityFileFormatException("No checkpoint has the layout " + number));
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
