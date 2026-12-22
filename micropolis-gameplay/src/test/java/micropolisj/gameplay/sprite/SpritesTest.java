package micropolisj.gameplay.sprite;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Iterator;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.Sprite;
import micropolisj.gameplay.TownFixture;
import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.Test;

class SpritesTest {

  private static final int TILE_PIXELS = 16;

  private final CityParts parts = TownFixture.flatParts(1);
  private final Sprites sprites = new Sprites();

  @Test
  void findsASpriteByItsKind() {
    MonsterSprite monster = new MonsterSprite(parts, 10, 10);

    sprites.add(monster);

    assertThat(sprites.find(SpriteKind.GOD)).isSameAs(monster);
  }

  @Test
  void findsNothingOfAKindThatIsNotThere() {
    sprites.add(new MonsterSprite(parts, 10, 10));

    assertThat(sprites.has(SpriteKind.TOR)).isFalse();
  }

  @Test
  void cannotBeChangedThroughItsView() {
    sprites.add(new MonsterSprite(parts, 10, 10));
    Iterator<Sprite> view = sprites.view().iterator();
    view.next();

    assertThatThrownBy(view::remove).isInstanceOf(UnsupportedOperationException.class);
  }

  @Test
  void removesASpriteThatIsFinished() {
    sprites.add(new ExplosionSprite(parts, 5, 5));

    moveOften();

    assertThat(sprites.toArray()).isEmpty();
  }

  @Test
  void releasesAFinishedSprite() {
    assertThat(finishedExplosion().isReleased()).isTrue();
  }

  @Test
  void sendsTheHelicopterToATile() {
    sprites.add(new HelicopterSprite(parts, 60, 50));

    sprites.sendCopterTo(100, 80);

    assertThat(closestCopterDistance(100, 80)).isLessThanOrEqualTo(3);
  }

  /** How close, in tiles, the helicopter comes to a tile while it flies for a while. */
  private int closestCopterDistance(int xpos, int ypos) {
    int closest = Integer.MAX_VALUE;
    for (int i = 0; i < 300; i++) {
      sprites.moveAll();
      closest =
          Math.min(closest, sprites.nearestTileDistance(SpriteKind.COP, xpos, ypos, TILE_PIXELS));
    }
    return closest;
  }

  private ReleaseProbe finishedExplosion() {
    sprites.add(new ExplosionSprite(parts, 5, 5));
    Sprite explosion = sprites.toArray()[0];
    moveOften();
    return new ReleaseProbe(explosion);
  }

  private void moveOften() {
    for (int i = 0; i < 100; i++) {
      sprites.moveAll();
    }
  }
}
