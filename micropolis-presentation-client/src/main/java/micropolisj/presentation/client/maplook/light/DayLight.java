package micropolisj.presentation.client.maplook.light;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import micropolisj.presentation.client.maplook.NightTint;
import micropolisj.presentation.client.maplook.TileTint;
import micropolisj.presentation.client.maplook.TileTints;

/**
 * The light of the day: from a part of the day (see {@link DayLightSteps}) the tint of the map,
 * which blends from the color of one phase to that of the next, so that the city passes through
 * dawn, day, dusk and night as the day outside does.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DayLight {
  private static final int WHOLE = 1000;

  private static final int DAWN_DARK_UNTIL = 50;
  private static final int DUSK_DARK_FROM = 550;

  // a cool light in the morning and a warm red one in the evening
  private static final TileTint DAWN_WASH = new ColorWash(880, 940, 1000);
  private static final TileTint DUSK_WASH = new ColorWash(1000, 740, 540);

  /** The phase of the day at {@code partOfDay}. */
  public static DayPhase phaseAt(float partOfDay) {
    int permille = permilleOf(partOfDay);
    int end = 0;
    for (DayPhase phase : DayPhase.values()) {
      end += phase.getSharePermille();
      if (permille < end) {
        return phase;
      }
    }
    return DayPhase.NIGHT;
  }

  /**
   * The tint of the map at {@code partOfDay}: the tint of a phase in its middle, a blend of the two
   * neighboring ones in between.
   */
  public static TileTint tintAt(float partOfDay) {
    LightMix mix = mixAt(partOfDay);
    if (mix.toPermille() == 0) {
      return tintOf(mix.from());
    }
    return new DayLightTint(tintOf(mix.from()), tintOf(mix.to()), mix.toPermille());
  }

  /**
   * Whether it is dark at {@code partOfDay}: the night, the second half of the dusk and the first
   * half of the dawn, so that cars switch their headlights on while the light is fading.
   */
  public static boolean isNight(float partOfDay) {
    DayPhase phase = phaseAt(partOfDay);
    int permille = permilleOf(partOfDay);
    return switch (phase) {
      case NIGHT -> true;
      case DUSK -> permille >= DUSK_DARK_FROM;
      case DAWN -> permille < DAWN_DARK_UNTIL;
      case DAY -> false;
    };
  }

  /** The phases to mix and how much of the second at {@code partOfDay}. */
  public static LightMix mixAt(float partOfDay) {
    DayPhase[] phases = DayPhase.values();
    int permille = permilleOf(partOfDay);
    int start = 0;
    for (int index = 0; index < phases.length; index++) {
      DayPhase phase = phases[index];
      int middle = start + phase.getSharePermille() / 2;
      if (permille == middle) {
        return new LightMix(phase, phase, 0);
      }
      DayPhase next = phases[(index + 1) % phases.length];
      int nextMiddle = start + phase.getSharePermille() + next.getSharePermille() / 2;
      if (permille > middle && permille < nextMiddle) {
        return mix(phase, next, permille - middle, nextMiddle - middle);
      }
      start += phase.getSharePermille();
    }
    // before the middle of the dawn: the end of the night, which wraps around
    DayPhase night = DayPhase.NIGHT;
    int nightMiddle = WHOLE - night.getSharePermille() / 2;
    int dawnMiddle = DayPhase.DAWN.getSharePermille() / 2;
    int sinceNight = permille + WHOLE - nightMiddle;
    return mix(night, DayPhase.DAWN, sinceNight, WHOLE - nightMiddle + dawnMiddle);
  }

  private static LightMix mix(DayPhase from, DayPhase to, int passed, int distance) {
    return new LightMix(from, to, passed * WHOLE / distance);
  }

  /** The tint of {@code phase} in its middle. */
  public static TileTint tintOf(DayPhase phase) {
    return switch (phase) {
      case DAWN -> DAWN_WASH;
      case DAY -> TileTints.none();
      case DUSK -> DUSK_WASH;
      case NIGHT -> NightTint.night();
    };
  }

  private static int permilleOf(float partOfDay) {
    return Math.floorMod(Math.round(partOfDay * WHOLE), WHOLE);
  }
}
