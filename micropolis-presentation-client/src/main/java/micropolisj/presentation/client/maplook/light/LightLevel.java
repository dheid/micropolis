package micropolisj.presentation.client.maplook.light;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * How far the lights are on at a moment of the day: 0 by day, 1 in the middle of the night, half on
 * in the middle of dusk and dawn, and blended in between like the tint, so they fade in at dusk.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class LightLevel {
  private static final float WHOLE = 1000f;
  private static final float HALF = 0.5f;

  /** The share of the lights that burn at {@code mix}, from 0 to 1. */
  public static float forMix(LightMix mix) {
    float from = forPhase(mix.from());
    float to = forPhase(mix.to());
    return from + (to - from) * mix.toPermille() / WHOLE;
  }

  /** The share of the lights that burn in the middle of {@code phase}. */
  public static float forPhase(DayPhase phase) {
    return switch (phase) {
      case DAY -> 0f;
      case DUSK, DAWN -> HALF;
      case NIGHT -> 1f;
    };
  }
}
