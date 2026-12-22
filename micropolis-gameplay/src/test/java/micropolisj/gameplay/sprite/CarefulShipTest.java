package micropolisj.gameplay.sprite;

import static micropolisj.foundation.map.TileConstants.CHANNEL;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.LinkedHashSet;
import java.util.Set;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.MessageRecorder;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** Ships at a dead end, with and without the rule of careful pilots. */
class CarefulShipTest {

  private static final int EAST = 3;
  private static final int ROW = 50;
  private static final int WEST_END = 50;
  private static final int LENGTH = 10;
  private static final int MOVES = 5000;

  private static CityParts channel(int length, boolean careful) {
    CityParts parts = TownFixture.flatParts(1);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.CAREFUL_PILOTS, careful);
    for (int x = WEST_END; x < WEST_END + length; x++) {
      parts.getMap().setTile(x, ROW, CHANNEL);
    }
    return parts;
  }

  private static ShipSprite shipIn(CityParts parts) {
    ShipSprite ship = new ShipSprite(parts, WEST_END, ROW, EAST);
    parts.getSprites().add(ship);
    return ship;
  }

  private static Set<CityLocation> sail(ShipSprite ship) {
    Set<CityLocation> visited = new LinkedHashSet<>();
    for (int i = 0; i < MOVES && ship.isVisible(); i++) {
      ship.move();
      visited.add(new CityLocation(ship.getX() / 16, ship.getY() / 16));
    }
    return visited;
  }

  @Test
  void aShipSurvivesTheEndsOfAChannel() {
    ShipSprite ship = shipIn(channel(LENGTH, /* careful= */ true));

    sail(ship);

    assertThat(ship.isVisible()).isTrue();
  }

  @Test
  void aShipSailsToBothEndsAndNeverOverLand() {
    // from the middle, so that reaching both ends takes turning back
    CityParts parts = channel(LENGTH, /* careful= */ true);
    ShipSprite ship = new ShipSprite(parts, WEST_END + LENGTH / 2, ROW, EAST);

    Set<CityLocation> visited = sail(ship);

    assertThat(visited)
        .hasSize(LENGTH)
        .allMatch(tile ->
            tile.getY() == ROW && tile.getX() >= WEST_END && tile.getX() < WEST_END + LENGTH);
  }

  @Test
  void aShipWithoutAnyWayDisappears() {
    ShipSprite ship = shipIn(channel(1, /* careful= */ true));

    ship.move();

    assertThat(ship.isVisible()).isFalse();
  }

  @Test
  void aShipWithoutAnyWayLeavesNoMessage() {
    CityParts parts = channel(1, /* careful= */ true);
    MessageRecorder recorder = new MessageRecorder();
    parts.getCityEvents().subscribe(recorder);

    shipIn(parts).move();

    assertThat(recorder.getMessages()).isEmpty();
  }

  @Test
  void aShipWithoutAnyWayDoesNotExplode() {
    CityParts parts = channel(1, /* careful= */ true);

    shipIn(parts).move();

    assertThat(parts.getSprites().view()).noneMatch(sprite -> sprite.getKind() == SpriteKind.EXP);
  }

  @Test
  void withoutTheRuleAShipIsWreckedAtADeadEnd() {
    CityParts parts = channel(1, /* careful= */ false);
    ShipSprite ship = shipIn(parts);

    ship.move();

    assertThat(ship.isVisible()).isFalse();
  }
}
