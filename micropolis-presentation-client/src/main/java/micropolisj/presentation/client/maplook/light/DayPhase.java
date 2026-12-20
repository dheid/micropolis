package micropolisj.presentation.client.maplook.light;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * The phases of a day in their order, which starts with the dawn; day and night are long, dawn and
 * dusk short.
 */
@RequiredArgsConstructor
public enum DayPhase {
  DAWN(100),
  DAY(400),
  DUSK(100),
  NIGHT(400);

  /** The share of the day in permille. */
  @Getter(AccessLevel.PACKAGE)
  private final int sharePermille;
}
