package micropolisj.presentation.client.maplook.motion;

import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.foundation.view.SpriteView;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.maplook.motion.curve.SpritePose;
import micropolisj.presentation.client.maplook.motion.curve.SpritePoses;
import micropolisj.presentation.client.particle.ParticleSource;

/** A view of 20 by 20 tiles over a map of dirt, with the tornado or the monster on it. */
final class DisasterWorld {
  static final int TILE_SIZE = 16;
  static final int VIEW_TILES = 20;

  private final SmokeMap map = new SmokeMap(2 * VIEW_TILES, VIEW_TILES);
  private final MapView view = new MapView(2 * VIEW_TILES, VIEW_TILES, TILE_SIZE);
  private SpriteView[] sprites = new SpriteView[0];

  private SpritePoses poses = SpritePoses::straight;

  /** The debris of the tornado. */
  @Getter(AccessLevel.PACKAGE)
  private final TornadoDebris debris =
      new TornadoDebris(() -> sprites, view, this::drawnPose, () -> 1000);

  /** The steps of the monster. */
  @Getter(AccessLevel.PACKAGE)
  private final MonsterSteps steps = new MonsterSteps(() -> sprites, () -> map, view, () -> 1000);

  DisasterWorld() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  /** The sprites that the map shows from now on. */
  DisasterWorld with(SpriteView... shown) {
    sprites = shown.clone();
    return this;
  }

  /** Where the sprites are drawn from now on. */
  DisasterWorld drawnBy(SpritePoses drawn) {
    poses = drawn;
    return this;
  }

  /** Water under every tile. */
  DisasterWorld flooded() {
    for (int row = 0; row < map.getHeight(); row++) {
      for (int column = 0; column < map.getWidth(); column++) {
        map.set(column, row, TileConstants.RIVER);
      }
    }
    return this;
  }

  /** A tornado that stands at a place, in sprite units. */
  static TrailSprite tornadoAt(int x, int y) {
    return new TrailSprite(SpriteKind.TOR, x, y, x, y, 1);
  }

  /** A monster that moved along a row. */
  static TrailSprite monster(int lastX, int x) {
    return new TrailSprite(SpriteKind.GOD, lastX, 160, x, 160, 1);
  }

  /** The particles of a source now. */
  static List<Puff> shown(ParticleSource source) {
    return PuffList.puffsOf(source);
  }

  /** The middle of a particle, in tiles from the left edge of the map. */
  float tileX(Puff puff) {
    return (puff.x() * view.getWidth() + puff.size() / 2) / TILE_SIZE;
  }

  /** The middle of a particle, in tiles from the top edge of the map. */
  float tileY(Puff puff) {
    return (puff.y() * view.getHeight() + puff.size() / 2) / TILE_SIZE;
  }

  private SpritePose drawnPose(SpriteView sprite, int glide) {
    return poses.poseOf(sprite, glide);
  }
}
