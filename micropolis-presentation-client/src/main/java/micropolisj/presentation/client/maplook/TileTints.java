package micropolisj.presentation.client.maplook;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** The tints of the large map. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TileTints {
  private static final TileTint UNCHANGED = (cell, argb) -> argb;

  /** The tint that leaves every color as it is. */
  public static TileTint none() {
    return UNCHANGED;
  }
}
