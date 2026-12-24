package micropolisj.presentation.client.music;

import java.time.Clock;
import java.time.LocalTime;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.evaluation.EvaluationView;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.maplook.light.DayLight;
import micropolisj.presentation.client.maplook.light.DayLightSteps;
import micropolisj.presentation.client.maplook.light.DayPhase;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.setting.MapLight;

/**
 * What is shown when the music asks. It holds a part of the city, so it is read and dropped at
 * once.
 *
 * @param city tells the city played from the next one
 * @param danger whether a disaster goes on there
 */
public record MusicScene(
    Object city, GameMode mode, int cityClass, boolean inhabited, MapLight light, Danger danger) {

  /** The scene of a city with the effects that the map shows. */
  public static MusicScene showing(
      EvaluationView evaluation,
      CitySettings settings,
      int population,
      GameOptions shown,
      Danger danger) {
    return new MusicScene(
        evaluation,
        settings.getOptions().mode(),
        evaluation.getCityClass(),
        population > 0,
        MapLight.chosenIn(shown),
        danger);
  }

  MusicSituation situationAt(Clock clock) {
    return new MusicSituation(cityClass, inhabited, phaseAt(clock));
  }

  private DayPhase phaseAt(Clock clock) {
    return switch (light) {
      case NIGHT -> DayPhase.NIGHT;
      case DAY -> DayPhase.DAY;
      // the phase of the light on the map, which changes only step by step
      case TIME_OF_DAY ->
          DayLight.phaseAt(DayLightSteps.partOfStep(DayLightSteps.stepOf(LocalTime.now(clock))));
    };
  }
}
