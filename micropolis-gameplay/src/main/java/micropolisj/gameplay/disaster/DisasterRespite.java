package micropolisj.gameplay.disaster;

import lombok.AccessLevel;
import lombok.Setter;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/**
 * Remembers when chance let the last disaster strike, for the rule that leaves the city alone for a
 * while afterwards. No city file keeps it.
 */
public final class DisasterRespite implements Checkpointed {

  /** Two years of 48 weeks. */
  private static final int RESPITE_WEEKS = 96;

  private static final int NEVER = -1;

  @Setter(AccessLevel.PACKAGE)
  private int struckAt = NEVER;

  /** Whether the last disaster is so recent that no further one strikes by chance. */
  boolean covers(int cityTime) {
    return struckAt != NEVER && cityTime >= struckAt && cityTime - struckAt < RESPITE_WEEKS;
  }

  /** Ends the respite, for a city that was loaded. */
  public void forget() {
    struckAt = NEVER;
  }

  @Override
  public void sync(StateCursor state) {
    struckAt = state.sync(struckAt);
  }
}
