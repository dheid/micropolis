package micropolisj.presentation.client.graph;

import com.google.common.collect.Sets;
import java.util.Set;
import micropolisj.gameplay.statistics.ChronicleEvent;

/** What a moment of the chronicle is, the most important first. */
public enum MomentSort {
  DISASTER,
  DECISION,
  MILESTONE;

  private static final Set<ChronicleEvent> DISASTERS =
      Sets.immutableEnumSet(
          ChronicleEvent.TORNADO,
          ChronicleEvent.EARTHQUAKE,
          ChronicleEvent.FLOOD,
          ChronicleEvent.MONSTER,
          ChronicleEvent.MELTDOWN,
          ChronicleEvent.FIRE);
  private static final Set<ChronicleEvent> DECISIONS =
      Sets.immutableEnumSet(ChronicleEvent.TAXES_RAISED, ChronicleEvent.TAXES_LOWERED);

  /** The sort of {@code event}: every event that is no disaster or decision is a milestone. */
  public static MomentSort ofEvent(ChronicleEvent event) {
    if (DISASTERS.contains(event)) {
      return DISASTER;
    }
    return DECISIONS.contains(event) ? DECISION : MILESTONE;
  }
}
