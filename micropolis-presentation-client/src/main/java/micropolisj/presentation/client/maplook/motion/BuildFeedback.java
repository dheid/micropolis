package micropolisj.presentation.client.maplook.motion;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.random.RandomGenerator;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.particle.ParticleSink;
import micropolisj.presentation.client.particle.ParticleSource;

/**
 * The answer of the map to a tool that was used (a click the player can feel): a ring of dust along
 * the lower edge of a new building, a cloud of rubble dust over a cleared area, a short cloud for
 * each new tile of a road, rail or wire, and a small bounce of the tiles of the area, except for
 * those lines, so that long strokes stay calm. It is told only what happened ({@link #applied}),
 * never asks the city, and a tool that failed is never reported, so it gives neither dust nor
 * bounce. The dust is made of particles of the map (in tiles), so that it stays at its place when
 * the view scrolls; it allocates nothing after its construction.
 */
public final class BuildFeedback implements ParticleSource {
  /** How many dust dots a tile of a ring along the lower edge or of a cloud gets. */
  public static final int DUST_DOTS_PER_TILE = 6;

  /** How long a dust dot lasts, from its start until it is gone. */
  public static final int DUST_MILLIS = 500;

  /** The most dust dots one use of a tool makes, so that a huge area stays a cloud. */
  public static final int MAX_DOTS_PER_STROKE = 240;

  /** The most bounces that run at a time. */
  public static final int MAX_BOUNCES = 4;

  /** How far the dots of a ring lie above and below the lower edge of the area, in tiles. */
  public static final float RING_SPREAD = 0.3f;

  /**
   * An area with a longer edge in tiles does not bounce, because it is a stroke, not a building.
   */
  public static final int MAX_BOUNCE_EDGE = 6;

  /** How far dust rises in its life, in tiles. */
  static final float RISE_TILES = 0.6f;

  /** The size of young dust in tile pixels, where 16 is one tile. */
  static final float YOUNG_SIZE = 3;

  /** The size of dust that is about to die out in tile pixels. */
  static final float OLD_SIZE = 1.5f;

  private static final int BUILD_DUST_RGB = 0xD8C8A8;
  private static final int RUBBLE_DUST_RGB = 0x8C7E6C;
  private static final int OPAQUE_PART = 200;
  private static final int ALPHA_SHIFT = 24;
  private static final float SIXTEENTHS = 16f;
  private static final float MILLIS_PER_SECOND = 1000f;

  /** How fast the dust drifts sideways at most, in tiles a second. */
  private static final float DRIFT = 0.5f;

  private static final float HALF = 0.5f;
  private static final int CAPACITY = 3 * MAX_DOTS_PER_STROKE;

  private final MapView view;
  private final RandomGenerator random;
  private final SmokePuffs buildDust = new SmokePuffs(CAPACITY);
  private final SmokePuffs rubbleDust = new SmokePuffs(CAPACITY);
  private final BuildBounces bounces = new BuildBounces(MAX_BOUNCES);

  public BuildFeedback(MapView view, RandomGenerator random) {
    this.view = checkNotNull(view);
    this.random = checkNotNull(random);
  }

  /** Reports that {@code tool} was used successfully on the tiles of {@code area}. */
  public void applied(MicropolisTool tool, CityRect area) {
    checkNotNull(tool);
    checkNotNull(area);
    if (!tool.changesCity()) {
      return;
    }
    boolean isLine = isLine(tool);
    if (tool == MicropolisTool.BULLDOZER || isLine) {
      cloud(isLine ? buildDust : rubbleDust, area);
    } else {
      ring(area);
    }
    if (!isLine && Math.max(area.getWidth(), area.getHeight()) <= MAX_BOUNCE_EDGE) {
      bounces.start(area.getX(), area.getY(), area.getWidth(), area.getHeight());
    }
  }

  /** Gives every bounce that runs to the sink. */
  public void forEachBounce(BounceSink sink) {
    bounces.forEach(sink);
  }

  @Override
  public void advance(int millis) {
    checkArgument(millis >= 0, "Time %s", millis);
    buildDust.advance(millis, DUST_MILLIS);
    rubbleDust.advance(millis, DUST_MILLIS);
    bounces.advance(millis);
  }

  /** Drops all dust and bounces, for the time the effect is off. */
  public void clear() {
    // the dust outlives the bounce, so one step of its life ends both
    advance(DUST_MILLIS);
  }

  @Override
  public boolean isSettled() {
    return buildDust.getCount() == 0 && rubbleDust.getCount() == 0 && bounces.isEmpty();
  }

  /** Gives each dust dot that is in view, at its place in parts of the view. */
  @Override
  public void forEach(ParticleSink sink) {
    if (view.getWidth() <= 0 || view.getHeight() <= 0) {
      return;
    }
    show(buildDust, BUILD_DUST_RGB, sink);
    show(rubbleDust, RUBBLE_DUST_RGB, sink);
  }

  private static boolean isLine(MicropolisTool tool) {
    return tool == MicropolisTool.ROADS
        || tool == MicropolisTool.WIDE_ROADS
        || tool == MicropolisTool.RAIL
        || tool == MicropolisTool.WIRE;
  }

  /**
   * Spreads the dots of a ring over the lower edge of the area; they drift away from its middle.
   */
  private void ring(CityRect area) {
    int dots = Math.min(area.getWidth() * DUST_DOTS_PER_TILE, MAX_DOTS_PER_STROKE);
    float middle = area.getX() + area.getWidth() * HALF;
    for (int i = 0; i < dots; i++) {
      float x = area.getX() + (i + HALF) / dots * area.getWidth();
      float y = area.getY() + area.getHeight() + (random.nextFloat() - HALF) * RING_SPREAD;
      float outward = (x - middle) / (area.getWidth() * HALF);
      buildDust.add(x, y, outward * DRIFT, 0);
    }
  }

  /** Scatters the dots of a cloud over the whole area. */
  private void cloud(SmokePuffs dust, CityRect area) {
    int dots =
        Math.min(area.getWidth() * area.getHeight() * DUST_DOTS_PER_TILE, MAX_DOTS_PER_STROKE);
    for (int i = 0; i < dots; i++) {
      dust.add(
          area.getX() + random.nextFloat() * area.getWidth(),
          area.getY() + random.nextFloat() * area.getHeight(),
          (random.nextFloat() * 2 - 1) * DRIFT,
          0);
    }
  }

  private void show(SmokePuffs dust, int rgb, ParticleSink sink) {
    for (int i = 0; i < dust.getCount(); i++) {
      int ageMillis = dust.age(i);
      float progress = ageMillis / (float) DUST_MILLIS;
      float tileX = dust.startX(i) + dust.drift(i) * ageMillis / MILLIS_PER_SECOND;
      float tileY = dust.startY(i) - RISE_TILES * progress;
      float size = YOUNG_SIZE + (OLD_SIZE - YOUNG_SIZE) * progress;
      float edge = size * view.getTileSize() / SIXTEENTHS;
      float left = tileX * view.getTileSize() - view.getOriginX() - edge / 2;
      float top = tileY * view.getTileSize() - view.getOriginY() - edge / 2;
      if (left + edge >= 0
          && top + edge >= 0
          && left <= view.getWidth()
          && top <= view.getHeight()) {
        int alpha = Math.round(OPAQUE_PART * (1 - progress));
        sink.dot(left / view.getWidth(), top / view.getHeight(), size, alpha << ALPHA_SHIFT | rgb);
      }
    }
  }
}
