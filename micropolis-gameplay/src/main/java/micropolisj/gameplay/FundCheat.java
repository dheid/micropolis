package micropolisj.gameplay;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

/**
 * The key word "fund" of the original game: money for the city, punished by an earthquake at every
 * fifth use. Like the original, the count is not saved.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class FundCheat {
  private static final int FUNDS_PER_USE = 10_000;
  private static final int USES_PER_EARTHQUAKE = 5;

  private final CityFinances finances;
  private final Disasters disasters;
  private int uses;

  /** Pays the city and punishes it when it is due. */
  public void use() {
    finances.spend(-FUNDS_PER_USE);
    uses++;
    if (uses == USES_PER_EARTHQUAKE) {
      uses = 0;
      disasters.earthquake();
    }
  }
}
