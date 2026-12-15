package micropolisj.presentation.playtest.check;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

/** What raised a finding. */
@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum Check {
  EXCEPTION(Severity.CRASH),
  TILE_VALUES(Severity.BROKEN_INVARIANT),
  FUNDS(Severity.BROKEN_INVARIANT),
  POPULATION(Severity.BROKEN_INVARIANT),
  POWER(Severity.BROKEN_INVARIANT),
  BUILDINGS(Severity.BROKEN_INVARIANT),
  SAVE_AND_LOAD(Severity.BROKEN_INVARIANT),
  FUNDS_JUMP(Severity.ANOMALY),
  POPULATION_JUMP(Severity.ANOMALY),
  SLOW_STEP(Severity.ANOMALY);

  private final Severity severity;
}
