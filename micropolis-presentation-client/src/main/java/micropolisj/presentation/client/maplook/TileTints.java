package micropolisj.presentation.client.maplook;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import micropolisj.presentation.client.maplook.light.DayLight;

/** The tints of the large map. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TileTints {
  private static final TileTint UNCHANGED = (cell, argb) -> argb;

  /** The tint that leaves every color as it is. */
  public static TileTint none() {
    return UNCHANGED;
  }

  /**
   * The light of the day at {@code partOfDay}, 0 to 1: {@link #none()} in the middle of the day,
   * {@link NightTint#night()} in the middle of the night and a blend of the neighbors in between.
   */
  public static TileTint dayLight(float partOfDay) {
    return DayLight.tintAt(partOfDay);
  }
}
