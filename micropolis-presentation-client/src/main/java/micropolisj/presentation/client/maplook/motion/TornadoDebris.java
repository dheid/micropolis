package micropolisj.presentation.client.maplook.motion;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.function.IntSupplier;
import java.util.function.Supplier;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.foundation.view.SpriteView;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.maplook.motion.curve.SpritePose;
import micropolisj.presentation.client.maplook.motion.curve.SpritePoses;
import micropolisj.presentation.client.particle.ParticleSink;
import micropolisj.presentation.client.particle.ParticleSource;

/**
 * The dust and debris that whirl around a tornado in the modern mode: while a tornado sprite is
 * shown, {@link #DEBRIS} dots circle its position on a flat ellipse of at most {@link
 * #RADIUS_TILES}, each at its own radius, speed and height, so that the cloud looks ragged. The
 * dots follow the sprite where the map draws it (see {@link SpritePoses}) and are gone with it,
 * because their places come from the sprite and the time alone. They are particles of the map (in
 * tiles). The source reads the sprites and never changes them, so the simulation is the same with
 * or without debris (AGENTS.md 6.1), and it allocates only the poses it asks for.
 */
public final class TornadoDebris implements ParticleSource {
  /** The number of dots around a tornado. */
  public static final int DEBRIS = 24;

  /** How far the dots circle from the middle of the tornado, at most, in tiles. */
  public static final float RADIUS_TILES = 1.5f;

  private static final int DUST_RGB = 0xA89878;
  private static final int DEBRIS_RGB = 0x4A4036;
  private static final int OPACITY = 190;
  private static final int ALPHA_SHIFT = 24;
  private static final float DUST_SIZE = 3;
  private static final float DEBRIS_SIZE = 2;
  private static final float SIXTEENTHS = 16f;
  private static final float MILLIS_PER_SECOND = 1000f;

  /** The smallest radius of a dot, as a share of {@link #RADIUS_TILES}. */
  private static final float INNER_SHARE = 0.4f;

  /** The slowest and the fastest turn of a dot, in turns a second. */
  private static final float SLOWEST_TURNS = 0.7f;

  private static final float TURN_RANGE = 0.8f;

  /** How much flatter than a circle the ellipse is: its height as a share of its width. */
  private static final float FLATNESS = 0.5f;

  /** How high a dot floats above the ground at most, as a share of its radius. */
  private static final float LIFT_SHARE = 0.25f;

  /** The golden ratio's fraction spreads the dots evenly without a random generator. */
  private static final double SPREAD = 0.618_033_988_7;

  private static final double FULL_TURN = 2 * Math.PI;

  private final Supplier<SpriteView[]> sprites;
  private final MapView view;
  private final SpritePoses poses;
  private final IntSupplier glidePermille;
  private final float[] radii = new float[DEBRIS];
  private final float[] lifts = new float[DEBRIS];
  private final float[] turnsPerSecond = new float[DEBRIS];
  private final double[] phases = new double[DEBRIS];
  private long elapsed;

  public TornadoDebris(
      Supplier<SpriteView[]> sprites, MapView view, SpritePoses poses, IntSupplier glidePermille) {
    this.sprites = sprites;
    this.view = view;
    this.poses = poses;
    this.glidePermille = glidePermille;
    for (int i = 0; i < DEBRIS; i++) {
      radii[i] = RADIUS_TILES * (INNER_SHARE + (1 - INNER_SHARE) * fraction(i, 1));
      lifts[i] = radii[i] * LIFT_SHARE * fraction(i, 2);
      turnsPerSecond[i] = SLOWEST_TURNS + TURN_RANGE * fraction(i, 3);
      phases[i] = FULL_TURN * fraction(i, 0);
    }
  }

  /** A number from 0 up to 1 that differs from dot to dot, and from salt to salt. */
  private static float fraction(int index, int salt) {
    double scaled = (index + 1) * SPREAD * (salt + 1) + salt * SPREAD;
    return (float) (scaled - Math.floor(scaled));
  }

  @Override
  public void advance(int millis) {
    checkArgument(millis >= 0, "Time %s", millis);
    elapsed += millis;
  }

  @Override
  public boolean isSettled() {
    return !isTornadoShown();
  }

  private boolean isTornadoShown() {
    for (SpriteView sprite : sprites.get()) {
      if (isTornado(sprite)) {
        return true;
      }
    }
    return false;
  }

  private static boolean isTornado(SpriteView sprite) {
    return sprite.isVisible() && sprite.getKind() == SpriteKind.TOR;
  }

  /** Gives each dot that is in view, at its place in parts of the view. */
  @Override
  public void forEach(ParticleSink sink) {
    int permille = glidePermille.getAsInt();
    for (SpriteView sprite : sprites.get()) {
      if (isTornado(sprite)) {
        SpritePose drawn = poses.poseOf(sprite, permille);
        circle(drawn.x() / SIXTEENTHS, drawn.y() / SIXTEENTHS, sink);
      }
    }
  }

  private void circle(float centerX, float centerY, ParticleSink sink) {
    for (int i = 0; i < DEBRIS; i++) {
      double angle = phases[i] + FULL_TURN * turnsPerSecond[i] * elapsed / MILLIS_PER_SECOND;
      float tileX = centerX + radii[i] * (float) Math.cos(angle);
      float tileY = centerY + FLATNESS * radii[i] * (float) Math.sin(angle) - lifts[i];
      boolean isDust = i % 2 == 0;
      int rgb = isDust ? DUST_RGB : DEBRIS_RGB;
      float size = isDust ? DUST_SIZE : DEBRIS_SIZE;
      ViewDots.place(view, tileX, tileY, size, OPACITY << ALPHA_SHIFT | rgb, sink);
    }
  }
}
