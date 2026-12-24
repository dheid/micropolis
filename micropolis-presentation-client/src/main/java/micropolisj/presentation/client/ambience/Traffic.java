package micropolisj.presentation.client.ambience;

import java.util.List;
import java.util.Set;
import java.util.random.RandomGenerator;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityRect;
import micropolisj.foundation.map.TileView;

/**
 * The traffic in three distances. Close up single cars pass on the roads around the middle of the
 * view. The rest of the view is a loop of light or dense traffic, a dense carpet in the centre of a
 * city, where the light traffic of the side streets melts into it. What lies just beyond the view
 * is the hum of the city. The images of the roads tell how much traffic there is, because the
 * simulation draws them by its traffic density.
 */
@RequiredArgsConstructor
final class Traffic implements AmbienceSource {
  private static final LoopRule LIGHT =
      new LoopRule("traffic-light", Set.of(TileGroup.LIGHT_TRAFFIC), 0.1f, 1, 0.6f);
  private static final LoopRule DENSE =
      new LoopRule("traffic-dense", Set.of(TileGroup.DENSE_TRAFFIC), 0.08f, 1, 0.6f);

  /** The loops step back behind the single cars. */
  private static final double BEHIND_CARS = 0.5;

  /** How many tiles beyond each edge of the view hum. */
  private static final int BEYOND = 10;

  /** The traffic per tile from which on the hum and the cars are at their most. */
  private static final double FULL_LOAD = 0.6;

  private static final double LOUDEST_HUM = 0.3;
  private static final double NIGHT_HUM = 0.6;
  private static final double FEWEST_PER_MINUTE = 4;
  private static final double MOST_PER_MINUTE = 30;
  private static final double NIGHT_CARS = 0.5;

  /** Rare, with at least 20 seconds between two of them. */
  private static final SingleSound HORN = SingleSound.carrying("horn", 40);

  private final RandomGenerator random;

  @Override
  public void addTo(AmbienceMix mix, AmbienceMoment moment) {
    if (moment.zoom() == ZoomRange.FAR) {
      return;
    }
    addLoops(mix, moment);
    addHum(mix, moment);
    addHorn(mix, moment);
    if (moment.zoom() == ZoomRange.NEAR) {
      addCars(mix, moment);
    }
  }

  private static void addLoops(AmbienceMix mix, AmbienceMoment moment) {
    double behind = moment.zoom() == ZoomRange.NEAR ? BEHIND_CARS : 1;
    double density = moment.density();
    double light = LIGHT.levelIn(moment) * behind;
    mix.loop(LIGHT.loop(), light * (1 - density));
    mix.loop(DENSE.loop(), DENSE.levelIn(moment) * behind);
    mix.loop(DENSE.loop(), light * density);
  }

  private static void addHum(AmbienceMix mix, AmbienceMoment moment) {
    TileView tiles = moment.map().tiles();
    CityRect view = moment.survey().getView();
    int left = view.getX() - BEYOND;
    int width = view.getWidth() + 2 * BEYOND;
    int bottom = view.getY() + view.getHeight();
    // the four strips around the view, so that the view is not counted again
    List<CityRect> strips =
        List.of(
            new CityRect(left, view.getY() - BEYOND, width, BEYOND),
            new CityRect(left, bottom, width, BEYOND),
            new CityRect(left, view.getY(), BEYOND, view.getHeight()),
            new CityRect(view.getX() + view.getWidth(), view.getY(), BEYOND, view.getHeight()));
    int area = 0;
    int load = 0;
    for (CityRect strip : strips) {
      area += Roads.area(tiles, strip);
      load += Roads.load(tiles, strip);
    }
    if (area == 0) {
      return;
    }
    // only what is busier than the view adds to it, as the view's own traffic is heard already
    double busier =
        (double) load / area
            - moment.survey().share(LIGHT.groups())
            - 2 * moment.survey().share(DENSE.groups());
    double loudest = moment.dark() ? LOUDEST_HUM * NIGHT_HUM : LOUDEST_HUM;
    mix.loop(WholeCity.HUM, Math.clamp(busier / FULL_LOAD, 0, 1) * loudest);
  }

  private void addHorn(AmbienceMix mix, AmbienceMoment moment) {
    if (moment.survey().share(DENSE.groups()) > 0) {
      TileView tiles = moment.map().tiles();
      CityRect view = moment.survey().getView();
      mix.single(
          HORN,
          () -> Roads.anyPlace(tiles, view, tile -> Roads.isJammedCrossing(tiles, tile), random));
    }
  }

  /** The busier the roads around the middle of the view, the more cars pass. */
  private void addCars(AmbienceMix mix, AmbienceMoment moment) {
    TileView tiles = moment.map().tiles();
    CityRect view = moment.survey().getView();
    CityRect middle =
        new CityRect(
            view.getX() + view.getWidth() / 4,
            view.getY() + view.getHeight() / 4,
            Math.max(1, view.getWidth() / 2),
            Math.max(1, view.getHeight() / 2));
    int load = Roads.load(tiles, middle);
    if (load == 0) {
      return;
    }
    double busy = Math.min(1, load / (FULL_LOAD * Roads.area(tiles, middle)));
    double perMinute = FEWEST_PER_MINUTE + busy * (MOST_PER_MINUTE - FEWEST_PER_MINUTE);
    mix.pass(
        moment.dark() ? perMinute * NIGHT_CARS : perMinute,
        () ->
            Roads.anyPlace(tiles, middle, tile -> Roads.hasTraffic(tiles, tile), random)
                .map(place -> new PassingRoad(place, Roads.runsAcross(tiles, place))));
  }
}
