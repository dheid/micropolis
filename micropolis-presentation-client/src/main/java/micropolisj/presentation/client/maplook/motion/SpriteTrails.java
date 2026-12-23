package micropolisj.presentation.client.maplook.motion;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.function.IntSupplier;
import java.util.function.Supplier;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.foundation.view.SpriteView;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.maplook.SpriteAltitude;
import micropolisj.presentation.client.maplook.motion.curve.SpritePose;
import micropolisj.presentation.client.maplook.motion.curve.SpritePoses;
import micropolisj.presentation.client.particle.ParticleSink;
import micropolisj.presentation.client.particle.ParticleSource;

/**
 * What the moving sprites leave behind in the modern mode: foam in two rows that spread behind the
 * stern of a ship and fade within {@link #WAKE_MILLIS}, a thin white trail behind an airplane in
 * flight, one dot every {@link #TRAIL_STEP} sprite units, that fades within {@link #TRAIL_MILLIS},
 * and a ring of dust on the ground under a helicopter every {@link #WASH_MILLIS}, over land only.
 * Other sprites leave nothing, and a sprite that stands still leaves nothing but the helicopter.
 *
 * <p>The traces follow the sprite where the map draws it (see {@link SpritePoses}), so that they do
 * not jump. They are particles of the map (in tiles), which stay where they were left when the view
 * scrolls. The source reads the sprites and the city and never changes them, so the simulation is
 * the same with or without traces (AGENTS.md 6.1), and it allocates only the poses it asks for.
 */
public final class SpriteTrails implements ParticleSource {
  /** How long the foam behind a ship lasts. */
  public static final int WAKE_MILLIS = 2500;

  /** The distance between two dots of the trail of an airplane, in sprite units. */
  public static final int TRAIL_STEP = 4;

  /** How long a dot of the trail of an airplane lasts. */
  public static final int TRAIL_MILLIS = 4000;

  /** The time between two rings of dust under a helicopter. */
  public static final int WASH_MILLIS = RotorWash.INTERVAL_MILLIS;

  private static final int WAKE_STEP = 4;
  private static final int WAKE_RGB = 0xEAF6FF;
  private static final int TRAIL_RGB = 0xFFFFFF;
  private static final int WAKE_OPACITY = 200;
  private static final int TRAIL_OPACITY = 170;
  private static final int ALPHA_SHIFT = 24;
  private static final float WAKE_SIZE = 3;
  private static final float TRAIL_SIZE = 2;

  /*
   * How far behind its position the stern of the ship and the tail of the airplane lie in the modern
   * pictures; only the modern mode has these traces.
   */
  private static final float STERN_UNITS = 18;
  private static final float TAIL_UNITS = 18;

  /** How fast the foam spreads sideways, in tiles a second. */
  private static final float SPREAD = 0.3f;

  private static final float SIXTEENTHS = 16f;

  /** Room for the foam, the trail and the dust of every sprite at a time. */
  private static final int CAPACITY = 768;

  private final Supplier<SpriteView[]> sprites;
  private final MapView view;
  private final SpritePoses poses;
  private final IntSupplier glidePermille;
  private final TrailDots dots = new TrailDots(CAPACITY);
  private final RotorWash wash;
  private final TrailRoute shipRoute = new TrailRoute();
  private final TrailRoute airplaneRoute = new TrailRoute();
  private final TrailStep foam = this::leaveFoam;
  private final TrailStep whiteDot = this::leaveWhiteDot;

  public SpriteTrails(
      Supplier<SpriteView[]> sprites,
      Supplier<? extends TileView> tiles,
      MapView view,
      SpritePoses poses,
      IntSupplier glidePermille) {
    this.sprites = sprites;
    this.view = view;
    this.poses = poses;
    this.glidePermille = glidePermille;
    wash = new RotorWash(dots, tiles);
  }

  @Override
  public void advance(int millis) {
    checkArgument(millis >= 0, "Time %s", millis);
    dots.advance(millis);
    int permille = glidePermille.getAsInt();
    boolean isHelicopterShown = false;
    for (SpriteView sprite : sprites.get()) {
      if (!sprite.isVisible()) {
        continue;
      }
      if (sprite.getKind() == SpriteKind.COP) {
        isHelicopterShown = true;
        SpritePose drawn = poses.poseOf(sprite, permille);
        wash.stir(drawn.x(), drawn.y(), millis);
      } else {
        leaveTraceOf(sprite, permille);
      }
    }
    shipRoute.endRound();
    airplaneRoute.endRound();
    if (!isHelicopterShown) {
      wash.stop();
    }
  }

  @Override
  public boolean isSettled() {
    return dots.getCount() == 0 && !isLeavingTraces();
  }

  /**
   * Whether a sprite that leaves traces is shown: a ship, an airplane in flight or a helicopter. A
   * sprite that stands still still counts, because it may move at any time.
   */
  public boolean isLeavingTraces() {
    for (SpriteView sprite : sprites.get()) {
      if (sprite.isVisible() && leavesTraces(sprite)) {
        return true;
      }
    }
    return false;
  }

  private static boolean leavesTraces(SpriteView sprite) {
    SpriteKind kind = sprite.getKind();
    return kind == SpriteKind.SHI
        || kind == SpriteKind.COP
        || (kind == SpriteKind.AIR && SpriteAltitude.altitudeOf(kind, sprite.getFrame()) > 0);
  }

  /** Gives each dot that is in view, at its place in parts of the view. */
  @Override
  public void forEach(ParticleSink sink) {
    if (view.getWidth() <= 0 || view.getHeight() <= 0) {
      return;
    }
    for (int i = 0; i < dots.getCount(); i++) {
      show(i, sink);
    }
  }

  private void show(int index, ParticleSink sink) {
    float size = dots.size(index);
    float edge = size * view.getTileSize() / SIXTEENTHS;
    float left = dots.tileX(index) * view.getTileSize() - view.getOriginX() - edge / 2;
    float top = dots.tileY(index) * view.getTileSize() - view.getOriginY() - edge / 2;
    if (left + edge < 0 || top + edge < 0 || left > view.getWidth() || top > view.getHeight()) {
      return;
    }
    sink.dot(left / view.getWidth(), top / view.getHeight(), size, dots.fadedColor(index));
  }

  private void leaveTraceOf(SpriteView sprite, int permille) {
    SpriteKind kind = sprite.getKind();
    if (kind == SpriteKind.SHI) {
      follow(shipRoute, sprite, permille, WAKE_STEP, foam);
    } else if (kind == SpriteKind.AIR && SpriteAltitude.altitudeOf(kind, sprite.getFrame()) > 0) {
      follow(airplaneRoute, sprite, permille, TRAIL_STEP, whiteDot);
    }
  }

  /** Along the way the sprite is drawn, from where it was drawn at the start of its step. */
  private void follow(
      TrailRoute route, SpriteView sprite, int permille, float step, TrailStep sink) {
    SpritePose from = poses.poseOf(sprite, 0);
    SpritePose drawn = poses.poseOf(sprite, permille);
    route.follow(from.x(), from.y(), drawn.x(), drawn.y(), step, sink);
  }

  /** Two dots behind the stern, which drift to either side. */
  private void leaveFoam(float x, float y) {
    float headingX = shipRoute.getHeadingX();
    float headingY = shipRoute.getHeadingY();
    float tileX = (x - headingX * STERN_UNITS) / SIXTEENTHS;
    float tileY = (y - headingY * STERN_UNITS) / SIXTEENTHS;
    int argb = WAKE_OPACITY << ALPHA_SHIFT | WAKE_RGB;
    dots.add(tileX, tileY, -headingY * SPREAD, headingX * SPREAD, WAKE_MILLIS, WAKE_SIZE, argb);
    dots.add(tileX, tileY, headingY * SPREAD, -headingX * SPREAD, WAKE_MILLIS, WAKE_SIZE, argb);
  }

  private void leaveWhiteDot(float x, float y) {
    int argb = TRAIL_OPACITY << ALPHA_SHIFT | TRAIL_RGB;
    float tileX = (x - airplaneRoute.getHeadingX() * TAIL_UNITS) / SIXTEENTHS;
    float tileY = (y - airplaneRoute.getHeadingY() * TAIL_UNITS) / SIXTEENTHS;
    dots.add(tileX, tileY, 0, 0, TRAIL_MILLIS, TRAIL_SIZE, argb);
  }
}
