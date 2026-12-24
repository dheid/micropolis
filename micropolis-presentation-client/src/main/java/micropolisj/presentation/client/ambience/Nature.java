package micropolisj.presentation.client.ambience;

import static micropolisj.presentation.client.ambience.SingleSound.closeUp;
import static micropolisj.presentation.client.ambience.TileGroup.EMPTY_LAND;
import static micropolisj.presentation.client.ambience.TileGroup.HOMES;
import static micropolisj.presentation.client.ambience.TileGroup.PARK;
import static micropolisj.presentation.client.ambience.TileGroup.SHORE;
import static micropolisj.presentation.client.ambience.TileGroup.WOODS;

import java.util.List;
import java.util.Set;
import java.util.random.RandomGenerator;
import lombok.RequiredArgsConstructor;

/**
 * The birds by day and the crickets by night in woods, parks and gardens. The denser the city in
 * view, the less is heard of them, and no bird sings where the air is bad.
 */
@RequiredArgsConstructor
final class Nature implements AmbienceSource {
  private static final Set<TileGroup> TREES = Set.of(WOODS, PARK);

  private static final List<LoopRule> BIRDS =
      List.of(
          new LoopRule("birds-day", TREES, 0.4f, 1, 0),
          // the birds of the gardens
          new LoopRule("birds-day", Set.of(HOMES), 0.5f, 0.5f, 0));

  private static final List<LoopRule> OTHERS =
      List.of(
          new LoopRule("leaves", Set.of(WOODS), 0.7f, 0.5f, 0.5f),
          new LoopRule("crickets-night", Set.of(WOODS, PARK, HOMES, EMPTY_LAND), 0.6f, 0, 0.7f));

  private static final List<SingleRule> BIRD_CALLS =
      List.of(
          new SingleRule(closeUp("bird-call", 12), Set.of(WOODS, PARK, HOMES), HeardAt.DAY),
          new SingleRule(closeUp("woodpecker", 45), Set.of(WOODS), HeardAt.DAY));

  private static final List<SingleRule> NIGHT_CALLS =
      List.of(
          new SingleRule(closeUp("owl-night", 40), Set.of(WOODS), HeardAt.NIGHT),
          new SingleRule(closeUp("frog", 30), Set.of(SHORE), HeardAt.NIGHT));

  /** The average pollution of the view, of 255, from which on no bird sings any more. */
  private static final float UNBREATHABLE = 100;

  private final RandomGenerator random;

  @Override
  public void addTo(AmbienceMix mix, AmbienceMoment moment) {
    double open = 1 - moment.density();
    double birds = open * cleanAirIn(moment);
    BIRDS.forEach(rule -> mix.loop(rule.loop(), birds * rule.levelIn(moment)));
    OTHERS.forEach(rule -> mix.loop(rule.loop(), open * rule.levelIn(moment)));
    if (birds > 0) {
      BIRD_CALLS.forEach(rule -> rule.offerTo(mix, moment, random));
    }
    NIGHT_CALLS.forEach(rule -> rule.offerTo(mix, moment, random));
  }

  private static double cleanAirIn(AmbienceMoment moment) {
    float pollution = moment.survey().average(moment.map().overlays().pollution());
    return Math.max(0, 1 - pollution / UNBREATHABLE);
  }
}
