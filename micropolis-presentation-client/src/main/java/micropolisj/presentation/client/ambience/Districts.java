package micropolisj.presentation.client.ambience;

import static micropolisj.presentation.client.ambience.SingleSound.carrying;
import static micropolisj.presentation.client.ambience.SingleSound.closeUp;
import static micropolisj.presentation.client.ambience.TileGroup.BUSY_SHOPS;
import static micropolisj.presentation.client.ambience.TileGroup.DENSE_HOMES;
import static micropolisj.presentation.client.ambience.TileGroup.HEAVY_INDUSTRY;
import static micropolisj.presentation.client.ambience.TileGroup.HOMES;
import static micropolisj.presentation.client.ambience.TileGroup.LIGHT_INDUSTRY;
import static micropolisj.presentation.client.ambience.TileGroup.PARK;
import static micropolisj.presentation.client.ambience.TileGroup.PORT;
import static micropolisj.presentation.client.ambience.TileGroup.POWER_PLANT;
import static micropolisj.presentation.client.ambience.TileGroup.SHORE;
import static micropolisj.presentation.client.ambience.TileGroup.SMALL_SHOPS;
import static micropolisj.presentation.client.ambience.TileGroup.STADIUM_GAME;

import java.util.List;
import java.util.Set;
import java.util.random.RandomGenerator;
import lombok.RequiredArgsConstructor;

/** What is heard of the buildings in view: the loop of each district and the sounds in it. */
@RequiredArgsConstructor
final class Districts implements AmbienceSource {
  private static final Set<TileGroup> INDUSTRY = Set.of(LIGHT_INDUSTRY, HEAVY_INDUSTRY);
  private static final Set<TileGroup> SHOPS = Set.of(SMALL_SHOPS, BUSY_SHOPS);

  // tuning values: a part of the view that a dense district of that kind really takes
  private static final List<LoopRule> LOOPS =
      List.of(
          new LoopRule("shore", Set.of(SHORE), 0.12f, 0.8f, 0.8f),
          new LoopRule("machines-light", Set.of(LIGHT_INDUSTRY), 0.25f, 1, 0.7f),
          new LoopRule("machines-heavy", Set.of(HEAVY_INDUSTRY), 0.25f, 1, 0.7f),
          new LoopRule("crowd-murmur", Set.of(BUSY_SHOPS), 0.3f, 0.9f, 0.5f),
          new LoopRule("crowd-murmur", Set.of(SMALL_SHOPS, DENSE_HOMES), 0.4f, 0.4f, 0.2f),
          new LoopRule("power-hum", Set.of(POWER_PLANT), 0.05f, 0.6f, 0.6f),
          new LoopRule("stadium-crowd", Set.of(STADIUM_GAME), 0.02f, 1, 1));

  private static final List<SingleRule> SINGLES =
      List.of(
          new SingleRule(closeUp("children-playing", 25), Set.of(PARK, HOMES), HeardAt.DAY),
          new SingleRule(closeUp("gull", 25), Set.of(SHORE, PORT), HeardAt.DAY),
          new SingleRule(carrying("ship-horn", 60), Set.of(PORT), HeardAt.DAY),
          new SingleRule(carrying("foghorn", 60), Set.of(PORT), HeardAt.NIGHT),
          new SingleRule(closeUp("buoy-bell", 40), Set.of(PORT), HeardAt.ANY_TIME),
          new SingleRule(closeUp("steam", 15), Set.of(HEAVY_INDUSTRY), HeardAt.ANY_TIME),
          new SingleRule(closeUp("metal-clank", 12), INDUSTRY, HeardAt.ANY_TIME),
          new SingleRule(carrying("factory-whistle", 120), INDUSTRY, HeardAt.DAY),
          new SingleRule(closeUp("shop-door-bell", 20), SHOPS, HeardAt.DAY),
          new SingleRule(closeUp("bicycle-bell", 40), SHOPS, HeardAt.DAY),
          new SingleRule(closeUp("power-crackle", 20), Set.of(POWER_PLANT), HeardAt.ANY_TIME),
          new SingleRule(carrying("stadium-cheer", 15), Set.of(STADIUM_GAME), HeardAt.ANY_TIME));

  private final RandomGenerator random;

  @Override
  public void addTo(AmbienceMix mix, AmbienceMoment moment) {
    LOOPS.forEach(rule -> mix.loop(rule.loop(), rule.levelIn(moment)));
    SINGLES.forEach(rule -> rule.offerTo(mix, moment, random));
  }
}
