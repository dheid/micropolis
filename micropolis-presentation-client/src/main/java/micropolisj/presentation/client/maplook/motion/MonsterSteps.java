package micropolisj.presentation.client.maplook.motion;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.function.IntSupplier;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.foundation.view.SpriteView;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.maplook.SpriteGlide;
import micropolisj.presentation.client.maplook.WaterShimmer;
import micropolisj.presentation.client.particle.ParticleSink;
import micropolisj.presentation.client.particle.ParticleSource;

/**
 * What the footsteps of the monster stir in the modern mode: every {@link #STEP_UNITS} sprite units
 * it walks, over water a ring of foam that widens to {@link #RING_TILES} and fades within {@link
 * #RING_MILLIS}, over land a low puff of dust that drifts a little and fades. A monster that stands
 * still, or other sprites, stir nothing.
 *
 * <p>The steps follow the monster where the map draws it, between its last and its new position
 * (see {@link SpriteGlide}), so that the rings do not jump. They are particles of the map (in
 * tiles), which stay where they were made when the view scrolls. The source reads the sprites and
 * the city and never changes them, so the simulation is the same with or without steps (AGENTS.md
 * 6.1), and it allocates nothing after its construction.
 */
@RequiredArgsConstructor
public final class MonsterSteps implements ParticleSource {
  /** The way the monster walks between two steps, in sprite units. */
  public static final int STEP_UNITS = 16;

  /** How far a ring of foam widens before it is gone, in tiles. */
  public static final float RING_TILES = 2;

  /** How long a ring of foam lasts. */
  public static final int RING_MILLIS = 800;

  /** The number of dots of a ring of foam. */
  public static final int RING_DOTS = 12;

  /** The number of dots of a puff of dust. */
  public static final int DUST_DOTS = 5;

  /** How long a puff of dust lasts. */
  public static final int DUST_MILLIS = 900;

  /**
   * How far the feet of the monster lie below its position, which is the middle of its picture: the
   * modern picture shows it standing, and only the modern mode has these steps.
   */
  private static final int FEET_UNITS = 7;

  private static final int FOAM_RGB = 0xEAF6FF;
  private static final int FOAM_OPACITY = 210;
  private static final float FOAM_SIZE = 2;
  private static final int DUST_RGB = 0xB5A07A;
  private static final int DUST_OPACITY = 170;
  private static final float DUST_SIZE = 3;
  private static final int ALPHA_SHIFT = 24;
  private static final float SIXTEENTHS = 16f;
  private static final float MILLIS_PER_SECOND = 1000f;

  /** The speed at which a ring widens so that it reaches its radius as it dies, tiles a second. */
  private static final float RING_SPEED = RING_TILES * MILLIS_PER_SECOND / RING_MILLIS;

  /** The dust spreads sideways at up to this much, in tiles a second. */
  private static final float DUST_SPREAD = 0.5f;

  /** The dust rises slowly, in tiles a second; the y axis points down. */
  private static final float DUST_RISE = -0.3f;

  /** Room for the rings and the dust of every step of a sprite that lives at a time. */
  private static final int CAPACITY = 384;

  private final Supplier<SpriteView[]> sprites;
  private final Supplier<? extends TileView> tiles;
  private final MapView view;
  private final IntSupplier glidePermille;
  private final TrailDots dots = new TrailDots(CAPACITY);
  private final TrailRoute route = new TrailRoute();
  private final TrailStep step = this::stir;

  @Override
  public void advance(int millis) {
    checkArgument(millis >= 0, "Time %s", millis);
    dots.advance(millis);
    int permille = glidePermille.getAsInt();
    for (SpriteView sprite : sprites.get()) {
      if (isMonster(sprite)) {
        float x = SpriteGlide.between(sprite.getLastX(), sprite.getX(), permille);
        float y = SpriteGlide.between(sprite.getLastY(), sprite.getY(), permille);
        route.follow(sprite.getLastX(), sprite.getLastY(), x, y, STEP_UNITS, step);
      }
    }
    route.endRound();
  }

  @Override
  public boolean isSettled() {
    return dots.getCount() == 0 && !isMonsterShown();
  }

  /** A monster that stands still still counts, because it may walk at any time. */
  private boolean isMonsterShown() {
    for (SpriteView sprite : sprites.get()) {
      if (isMonster(sprite)) {
        return true;
      }
    }
    return false;
  }

  private static boolean isMonster(SpriteView sprite) {
    return sprite.isVisible() && sprite.getKind() == SpriteKind.GOD;
  }

  /** Gives each dot that is in view, at its place in parts of the view. */
  @Override
  public void forEach(ParticleSink sink) {
    for (int i = 0; i < dots.getCount(); i++) {
      ViewDots.place(view, dots.tileX(i), dots.tileY(i), dots.size(i), dots.fadedColor(i), sink);
    }
  }

  private void stir(float x, float y) {
    float tileX = x / SIXTEENTHS;
    float tileY = (y + FEET_UNITS) / SIXTEENTHS;
    TileView map = tiles.get();
    int column = (int) Math.floor(tileX);
    int row = (int) Math.floor(tileY);
    if (!map.testBounds(column, row)) {
      return;
    }
    if (WaterShimmer.surfaceOf(map.getTile(column, row)) == WaterShimmer.NONE) {
      raiseDust(tileX, tileY);
    } else {
      ringOfFoam(tileX, tileY);
    }
  }

  private void ringOfFoam(float tileX, float tileY) {
    int argb = (FOAM_OPACITY << ALPHA_SHIFT) | FOAM_RGB;
    for (int i = 0; i < RING_DOTS; i++) {
      double angle = 2 * Math.PI * i / RING_DOTS;
      float speedX = (float) Math.cos(angle) * RING_SPEED;
      float speedY = (float) Math.sin(angle) * RING_SPEED;
      dots.add(tileX, tileY, speedX, speedY, RING_MILLIS, FOAM_SIZE, argb);
    }
  }

  private void raiseDust(float tileX, float tileY) {
    int argb = (DUST_OPACITY << ALPHA_SHIFT) | DUST_RGB;
    for (int i = 0; i < DUST_DOTS; i++) {
      float sideways = DUST_SPREAD * (2f * i / (DUST_DOTS - 1) - 1);
      dots.add(tileX, tileY, sideways, DUST_RISE, DUST_MILLIS, DUST_SIZE, argb);
    }
  }
}
