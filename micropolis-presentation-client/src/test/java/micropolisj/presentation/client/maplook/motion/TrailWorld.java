package micropolisj.presentation.client.maplook.motion;

import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.view.SpriteView;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.maplook.motion.curve.SpritePose;
import micropolisj.presentation.client.maplook.motion.curve.SpritePoses;

/** A view of 20 by 20 tiles over a map of dirt, with the sprites that stand on it. */
final class TrailWorld {
  static final int TILE_SIZE = 16;
  static final int VIEW_TILES = 20;

  private final SmokeMap map = new SmokeMap(2 * VIEW_TILES, VIEW_TILES);
  private final MapView view = new MapView(2 * VIEW_TILES, VIEW_TILES, TILE_SIZE);
  private SpriteView[] sprites = new SpriteView[0];
  private int permille = 1000;
  private SpritePoses poses = SpritePoses::straight;

  /** The source of the traces. */
  @Getter(AccessLevel.PACKAGE)
  private final SpriteTrails trails =
      new SpriteTrails(() -> sprites, () -> map, view, this::drawnPose, () -> permille);

  TrailWorld() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  /** The sprites that the map shows from now on. */
  TrailWorld with(SpriteView... shown) {
    sprites = shown.clone();
    return this;
  }

  /** How far the sprites have glided, in thousandths. */
  TrailWorld glidedTo(int thousandths) {
    permille = thousandths;
    return this;
  }

  /** Where the sprites are drawn from now on. */
  TrailWorld drawnBy(SpritePoses drawn) {
    poses = drawn;
    return this;
  }

  /** Water under every tile. */
  TrailWorld flooded() {
    for (int row = 0; row < map.getHeight(); row++) {
      for (int column = 0; column < map.getWidth(); column++) {
        map.set(column, row, TileConstants.RIVER);
      }
    }
    return this;
  }

  /** The particles now, their positions as pixels of the view at 16 pixels to a tile. */
  List<Puff> shown() {
    return PuffList.puffsOf(trails);
  }

  /** The horizontal pixel of a particle. */
  float pixelX(Puff puff) {
    return puff.x() * view.getWidth();
  }

  private SpritePose drawnPose(SpriteView sprite, int glide) {
    return poses.poseOf(sprite, glide);
  }
}
