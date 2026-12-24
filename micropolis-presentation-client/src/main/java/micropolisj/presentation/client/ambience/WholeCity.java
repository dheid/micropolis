package micropolisj.presentation.client.ambience;

import java.util.Set;

/**
 * What is heard from afar, where everything melts into the hum of all that is built and the wind
 * over what is not. Closer, the hum stays below the centre of the city only, and the wind is heard
 * over empty land and water.
 */
final class WholeCity implements AmbienceSource {
  private static final String HUM = "city-hum";
  private static final String WIND = "wind-high";

  private static final Set<TileGroup> BARE =
      Set.of(TileGroup.EMPTY_LAND, TileGroup.WATER, TileGroup.SHORE);

  private static final Set<TileGroup> NATURE =
      Set.of(TileGroup.EMPTY_LAND, TileGroup.WATER, TileGroup.SHORE, TileGroup.WOODS);

  /** The part of the view that is built up where the hum is at its loudest. */
  private static final float LARGE_CITY = 0.6f;

  /** The level of the hum below the loops of a dense district. */
  private static final double HUM_OF_THE_CENTRE = 0.3;

  /** From this part of the view on nothing else matters. */
  private static final float ALL_BUT_ALL = 0.97f;

  private static final double WIND_FROM_AFAR = 0.5;
  private static final double WIND_CLOSE_UP = 0.3;

  @Override
  public void addTo(AmbienceMix mix, AmbienceMoment moment) {
    float nature = moment.survey().share(NATURE);
    if (moment.zoom() == ZoomRange.FAR) {
      mix.loop(HUM, Math.sqrt(Math.min(1, (1 - nature) / LARGE_CITY)));
      mix.loop(WIND, Math.sqrt(nature) * WIND_FROM_AFAR);
      return;
    }
    if (moment.zoom() == ZoomRange.MIDDLE) {
      mix.loop(HUM, moment.density() * HUM_OF_THE_CENTRE);
    }
    if (isBare(moment.survey())) {
      mix.loop(WIND, WIND_CLOSE_UP);
    }
  }

  /** Whether next to nothing but empty land and water is in view. */
  static boolean isBare(ViewSurvey survey) {
    return survey.share(BARE) > ALL_BUT_ALL;
  }
}
