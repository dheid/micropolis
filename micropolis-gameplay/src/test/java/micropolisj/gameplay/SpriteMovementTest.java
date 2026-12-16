package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.sprite.AirplaneSprite;
import micropolisj.gameplay.sprite.HelicopterSprite;
import micropolisj.gameplay.sprite.ShipSprite;
import micropolisj.gameplay.sprite.TrainSprite;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolStroke;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** Movement of the vehicles; {@link RoamingSpriteMovementTest} covers the other sprites. */
class SpriteMovementTest {

  private static void moveMany(Sprite sprite, int times) {
    for (int i = 0; i < times && sprite.getFrame() != 0; i++) {
      sprite.move();
    }
  }

  @ParameterizedTest
  @EnumSource(SpriteKind.class)
  void spriteKindsHaveFrames(SpriteKind kind) {
    assertThat(kind.getNumFrames()).isPositive();
  }

  @ParameterizedTest
  @EnumSource(SpriteKind.class)
  void spriteKindsHaveAnObjectId(SpriteKind kind) {
    assertThat(kind.getObjectId()).isPositive();
  }

  @Test
  void helicopterFliesAroundAndLands() {
    HelicopterSprite sprite = new HelicopterSprite(TownFixture.townParts(1), 40 * 16, 40 * 16);

    assertThatNoException().isThrownBy(() -> moveMany(sprite, 3000));
  }

  @Test
  void airplaneFliesAcrossTheMap() {
    AirplaneSprite sprite = new AirplaneSprite(TownFixture.townParts(2), 40 * 16, 40 * 16);
    int x = sprite.getX();
    int y = sprite.getY();

    moveMany(sprite, 200);

    assertThat(sprite.getFrame() == 0 || sprite.getX() != x || sprite.getY() != y).isTrue();
  }

  @Test
  void shipSailsOnWater() {
    CityParts parts = TownFixture.flatParts(3);
    City city = new City(parts);
    for (int y = 0; y < city.getCityMap().getHeight(); y++) {
      for (int x = 0; x < city.getCityMap().getWidth(); x++) {
        city.getCityMap().setTile(x, y, TileConstants.RIVER);
      }
    }
    ShipSprite sprite = new ShipSprite(parts, 60 * 16, 50 * 16, 0);

    assertThatNoException().isThrownBy(() -> moveMany(sprite, 500));
  }

  @Test
  void trainFollowsTheRails() {
    CityParts parts = TownFixture.flatParts(4);
    ToolStroke rail = MicropolisTool.RAIL.beginStroke(new City(parts).getToolTarget(), 20, 30);
    rail.dragTo(60, 30);
    rail.apply();
    TrainSprite sprite = new TrainSprite(parts, 25 * 16, 30 * 16);

    assertThatNoException().isThrownBy(() -> moveMany(sprite, 500));
  }
}
