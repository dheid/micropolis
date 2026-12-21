package micropolisj.gameplay.state;

import static com.google.common.base.Preconditions.checkState;

import com.google.common.primitives.ImmutableIntArray;
import java.util.Arrays;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

/**
 * A place in the numbers of a checkpoint. A writing cursor appends the value it is given and
 * returns it; a reading cursor ignores it and returns the next number of the checkpoint.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class StateCursor {

  private static final int NONE = -1;

  private final ImmutableIntArray.Builder numbers = ImmutableIntArray.builder();
  private final @Nullable ImmutableIntArray source;
  private final StateLayout layout;
  private int position;

  /** A cursor that writes the state in the current layout. */
  public static StateCursor writing() {
    return new StateCursor(null, StateLayout.CURRENT);
  }

  /** A cursor that reads a state written in the layout. */
  public static StateCursor reading(ImmutableIntArray numbers, StateLayout layout) {
    return new StateCursor(numbers, layout);
  }

  /**
   * Syncs a part that the layout added, which a state of an earlier layout does not hold: reading
   * one, the cursor lets the part start empty instead.
   *
   * @param empty makes the part empty
   */
  public void since(StateLayout added, Checkpointed part, Runnable empty) {
    if (layout.includes(added)) {
      part.sync(this);
    } else {
      empty.run();
    }
  }

  public boolean isReading() {
    return source != null;
  }

  public int sync(int value) {
    if (source == null) {
      numbers.add(value);
      return value;
    }
    checkState(position < source.length(), "the checkpoint ends too early");
    int read = source.get(position);
    position++;
    return read;
  }

  public boolean sync(boolean value) {
    return sync(value ? 1 : 0) != 0;
  }

  /** Keeps the place of the constant in its enum, so that the order of the constants matters. */
  public <E extends Enum<E>> @Nullable E sync(@Nullable E value, Class<E> type) {
    List<E> constants = Arrays.asList(type.getEnumConstants());
    int place = sync(value == null ? NONE : constants.indexOf(value));
    checkState(place >= NONE && place < constants.size(), "no constant %s", place);
    return place == NONE ? null : constants.get(place);
  }

  /** Writes the values or fills the array, which must be as long as the one that was written. */
  public void syncAll(int... values) {
    int length = sync(values.length);
    checkState(length == values.length, "%s values, but %s expected", length, values.length);
    for (int i = 0; i < values.length; i++) {
      values[i] = sync(values[i]);
    }
  }

  /**
   * Syncs the number of elements that follow. Each takes at least one number, so a checkpoint
   * cannot claim more than it holds, which a reader could not allocate.
   */
  public int syncCount(int count) {
    int read = sync(count);
    checkState(
        source == null || (read >= 0 && read <= source.length() - position),
        "the checkpoint cannot hold %s elements",
        read);
    return read;
  }

  /** What a writing cursor has collected. */
  public ImmutableIntArray written() {
    return numbers.build();
  }

  /** Whether a reading cursor has taken every number. */
  public boolean isAtEnd() {
    return source != null && position == source.length();
  }
}
