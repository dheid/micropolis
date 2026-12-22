package micropolisj.gameplay.sprite;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.Sprite;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

class TornadoTrackTest {

  private static CityParts trackingCity(long seed) {
    CityParts parts = TownFixture.flatParts(seed);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.TORNADO_TRACK, /* on= */ true);
    return parts;
  }

  /** Where the tornado is and where it heads after each step. */
  private static List<String> walk(Sprite tornado, int steps) {
    List<String> positions = new ArrayList<>();
    for (int i = 0; i < steps; i++) {
      tornado.move();
      positions.add(tornado.getX() + "," + tornado.getY() + "," + tornado.getDir());
    }
    return positions;
  }

  private static long distanceTravelled(CityParts parts) {
    Sprite tornado = new TornadoSprite(parts, 60, 50);
    int startX = tornado.getX();
    int startY = tornado.getY();
    walk(tornado, 200);
    return Math.round(Math.hypot(tornado.getX() - startX, tornado.getY() - startY));
  }

  private static int headingIn(CityParts parts) {
    return checkNotNull(parts.getSprites().find(SpriteKind.TOR)).getDir();
  }

  @Test
  void withoutTheRuleItWalksAsBefore() {
    CityParts parts = TownFixture.flatParts(1);

    assertThat(walk(new TornadoSprite(parts, 50, 50), 8))
        .containsExactly(
            "808,811,0",
            "806,813,0",
            "809,813,0",
            "809,816,0",
            "811,818,0",
            "809,820,0",
            "811,822,0",
            "809,824,0");
  }

  @Test
  void takesAHeadingOnItsFirstMove() {
    Sprite tornado = new TornadoSprite(trackingCity(1), 50, 50);

    tornado.move();

    assertThat(tornado.getDir()).isBetween(1, 8);
  }

  @Test
  void turnsByAtMostOneEighthAtATime() {
    Sprite tornado = new TornadoSprite(trackingCity(1), 50, 50);
    List<Integer> headings = new ArrayList<>();
    for (int i = 0; i < 2000; i++) {
      tornado.move();
      headings.add(tornado.getDir());
    }

    List<Integer> turns =
        IntStream.range(1, headings.size())
            .mapToObj(i -> Math.floorMod(headings.get(i) - headings.get(i - 1), 8))
            .toList();

    assertThat(turns).containsOnly(0, 1, 7);
  }

  @Test
  void travelsFartherThanWithoutTheRule() {
    long tracked =
        IntStream.range(0, 100).mapToLong(seed -> distanceTravelled(trackingCity(seed))).sum();
    long shaking =
        IntStream.range(0, 100)
            .mapToLong(seed -> distanceTravelled(TownFixture.flatParts(seed)))
            .sum();

    assertThat(tracked).isGreaterThan(shaking);
  }

  @Test
  void theSameSeedGivesTheSameTrack() {
    List<String> first = walk(new TornadoSprite(trackingCity(3), 50, 50), 300);

    assertThat(walk(new TornadoSprite(trackingCity(3), 50, 50), 300)).isEqualTo(first);
  }

  @Test
  void aCheckpointKeepsTheHeading() {
    CityParts parts = trackingCity(1);
    Sprite tornado = new TornadoSprite(parts, 50, 50);
    parts.getSprites().add(tornado);
    tornado.move();
    CityParts restored = trackingCity(2);

    new City(restored)
        .getStorage()
        .getCheckpoints()
        .restore(new City(parts).getStorage().getCheckpoints().capture());

    assertThat(headingIn(restored)).isNotZero().isEqualTo(tornado.getDir());
  }
}
