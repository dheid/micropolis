package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.sprite.ShipSprite;
import org.junit.jupiter.api.Test;

/** How ships get wrecked or leave the map. */
class ShipWreckTest {

  private static CityParts cityWithChannelRow(long seed, int row) {
    CityParts parts = TownFixture.flatParts(seed);
    for (int x = 0; x < parts.getMap().getWidth(); x++) {
      parts.getMap().setTile(x, row, TileConstants.CHANNEL);
    }
    return parts;
  }

  private static ShipSprite shipMovedOnLand(CityParts parts) {
    ShipSprite ship = new ShipSprite(parts, 60, 50, 3);
    for (int i = 0; i < 40 && ship.getFrame() != 0; i++) {
      ship.move();
    }
    return ship;
  }

  private static CityParts cityWithoutDisasters() {
    CityParts parts = TownFixture.flatParts(1);
    parts.getSettings().toggleDisasters();
    return parts;
  }

  @Test
  void shipOnLandWrecksItself() {
    assertThat(shipMovedOnLand(TownFixture.flatParts(1)).getFrame()).isZero();
  }

  @Test
  void shipOnLandExplodes() {
    CityParts parts = TownFixture.flatParts(1);

    shipMovedOnLand(parts);

    assertThat(parts.getSprites().has(SpriteKind.EXP)).isTrue();
  }

  @Test
  void shipOnLandSurvivesWhenDisastersAreOff() {
    assertThat(shipMovedOnLand(cityWithoutDisasters()).getFrame()).isNotZero();
  }

  @Test
  void shipOnLandDoesNotExplodeWhenDisastersAreOff() {
    CityParts parts = cityWithoutDisasters();

    shipMovedOnLand(parts);

    assertThat(parts.getSprites().has(SpriteKind.EXP)).isFalse();
  }

  @Test
  void shipInADeadEndChannelWrecksItself() {
    CityParts parts = cityWithChannelRow(2, 50);
    ShipSprite ship = new ShipSprite(parts, 60, 50, 3);

    for (int i = 0; i < 3000 && ship.getFrame() != 0; i++) {
      ship.move();
    }

    assertThat(ship.getFrame()).isZero();
  }

  @Test
  void shipLeavesTheMapWhenItSailsOutside() {
    CityParts parts = cityWithChannelRow(3, 50);
    ShipSprite ship = new ShipSprite(parts, 0, 50, 7);
    ship.setX(-100);

    for (int i = 0; i < 20 && ship.getFrame() != 0; i++) {
      ship.move();
    }

    assertThat(ship.getFrame()).isZero();
  }
}
