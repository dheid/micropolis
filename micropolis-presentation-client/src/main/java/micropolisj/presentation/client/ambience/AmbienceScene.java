package micropolisj.presentation.client.ambience;

import java.time.Clock;
import java.time.LocalTime;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.maplook.light.DayLight;
import micropolisj.presentation.client.maplook.light.DayLightSteps;
import micropolisj.presentation.client.setting.MapLight;

/**
 * What is shown when the ambience asks. It holds a part of the city, so it is read and dropped at
 * once.
 *
 * @param light the light of the map, which decides whether it shows the night
 */
public record AmbienceScene(MapSource map, GameMode mode, MapLight light, boolean savingBattery) {

  /** Whether the ambience belongs to it: only the modern mode has one, and it costs energy. */
  boolean hasAmbience() {
    return mode == GameMode.MODERN && !savingBattery;
  }

  boolean isDark(Clock clock) {
    return switch (light) {
      case NIGHT -> true;
      case DAY -> false;
      case TIME_OF_DAY -> isNightAt(LocalTime.now(clock));
    };
  }

  private static boolean isNightAt(LocalTime time) {
    return DayLight.isNight(DayLightSteps.partOfStep(DayLightSteps.stepOf(time)));
  }
}
