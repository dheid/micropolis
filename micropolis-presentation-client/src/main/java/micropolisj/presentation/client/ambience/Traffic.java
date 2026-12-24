package micropolisj.presentation.client.ambience;

import java.util.Set;

/**
 * The cars on the roads in view: single ones at the edge of the city, a dense carpet in its centre,
 * where the light traffic of the side streets melts into it. The images of the roads tell how much
 * traffic there is, because the simulation draws them by its traffic density.
 */
final class Traffic implements AmbienceSource {
  private static final LoopRule LIGHT =
      new LoopRule("traffic-light", Set.of(TileGroup.LIGHT_TRAFFIC), 0.1f, 1, 0.6f);
  private static final LoopRule DENSE =
      new LoopRule("traffic-dense", Set.of(TileGroup.DENSE_TRAFFIC), 0.08f, 1, 0.6f);

  @Override
  public void addTo(AmbienceMix mix, AmbienceMoment moment) {
    double density = moment.density();
    double light = LIGHT.levelIn(moment);
    mix.loop(LIGHT.loop(), light * (1 - density));
    mix.loop(DENSE.loop(), DENSE.levelIn(moment));
    mix.loop(DENSE.loop(), light * density);
  }
}
