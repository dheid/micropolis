package micropolisj.presentation.client.maplook.motion;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.OptionalLong;
import java.util.function.Supplier;
import java.util.random.RandomGenerator;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.TileView;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.particle.ParticleSink;
import micropolisj.presentation.client.particle.ParticleSource;

/**
 * A flock of birds that now and then crosses woods or water in view: {@link #FLOCK_SIZE} dark dots
 * in a loose V start at a tile of woods or water, fly {@link #FLOCK_TILES} tiles in a straight line
 * and are gone. The pause between two flocks lasts {@link #FLOCK_PAUSE_MILLIS} on average, from
 * half to one and a half times as long, and starts when the last flock is gone, so that there is
 * never more than one. The birds are particles of the map (in tiles), so that they stay in place
 * when the view scrolls. It reads the city and never changes it, so the simulation is the same with
 * or without birds (AGENTS.md 6.1), and it allocates nothing after its construction.
 */
@RequiredArgsConstructor
public final class Wildlife implements ParticleSource {
  /** The time between the end of a flock and the start of the next, on average. */
  public static final int FLOCK_PAUSE_MILLIS = 20_000;

  /** How many birds a flock has. */
  public static final int FLOCK_SIZE = 7;

  /** How far a flock flies, in tiles. */
  public static final int FLOCK_TILES = 12;

  /** How long a flock is on its way, from its start until it is gone. */
  public static final int FLOCK_MILLIS = 12_000;

  /** The time a flock takes to appear and to vanish. */
  static final int FADE_MILLIS = 1000;

  /** The color of a bird, a dark blue grey. */
  static final int BIRD_RGB = 0x20262E;

  /** The size of a bird in tile pixels, where 16 is one tile. */
  static final float BIRD_SIZE = 3;

  private static final int BIRD_ALPHA = 230;
  private static final int ALPHA_SHIFT = 24;
  private static final float SIXTEENTHS = 16f;
  private static final float FULL_TURN = (float) (2 * Math.PI);

  private static final float HALF = 0.5f;

  /** How far from a bird a tile still counts as under it, in tiles: the dots are tiny. */
  private static final float REACH_TILES = 1;

  /** The tiles of the city at the time, and the part of them that the view shows. */
  private final Supplier<? extends TileView> tiles;

  private final MapView view;
  private final RandomGenerator random;
  private final FlockSites sites = new FlockSites();
  private int waitMillis = Integer.MIN_VALUE;
  private boolean isFlying;
  private int ageMillis;
  private FlockFlight flight = new FlockFlight(0, 0, 0, 0);

  @Override
  public void advance(int millis) {
    checkArgument(millis >= 0, "Time %s", millis);
    startPauseOnce();
    if (isFlying) {
      ageMillis += millis;
      endFlockWhenDone();
      return;
    }
    waitMillis -= millis;
    if (waitMillis <= 0) {
      startFlock(-waitMillis);
    }
  }

  /** Gives each bird that is in view, at its place in parts of the view. */
  @Override
  public void forEach(ParticleSink sink) {
    if (!isFlying || view.getWidth() <= 0 || view.getHeight() <= 0) {
      return;
    }
    float progress = ageMillis / (float) FLOCK_MILLIS;
    int alpha = Math.round(BIRD_ALPHA * fade());
    for (int bird = 0; bird < FLOCK_SIZE; bird++) {
      show(bird, progress, alpha, sink);
    }
  }

  /** Settled between two flocks: nothing is drawn, so no frame is needed before the next one. */
  @Override
  public boolean isSettled() {
    return !isFlying;
  }

  /** While no flock flies: after how long the next one is due, so that no frame runs till then. */
  @Override
  public OptionalLong nextChangeInMillis() {
    if (isFlying) {
      return OptionalLong.empty();
    }
    startPauseOnce();
    return OptionalLong.of(waitMillis);
  }

  /** Whether a bird of the flying flock is over that tile, or right beside it. */
  public boolean isBirdAt(int column, int row) {
    if (!isFlying) {
      return false;
    }
    float progress = ageMillis / (float) FLOCK_MILLIS;
    for (int bird = 0; bird < FLOCK_SIZE; bird++) {
      if (Math.abs(flight.getTileX(bird, progress) - column - HALF) <= REACH_TILES
          && Math.abs(flight.getTileY(bird, progress) - row - HALF) <= REACH_TILES) {
        return true;
      }
    }
    return false;
  }

  private void show(int bird, float progress, int alpha, ParticleSink sink) {
    float edge = BIRD_SIZE * view.getTileSize() / SIXTEENTHS;
    float left =
        flight.getTileX(bird, progress) * view.getTileSize() - view.getOriginX() - edge / 2;
    float top = flight.getTileY(bird, progress) * view.getTileSize() - view.getOriginY() - edge / 2;
    if (left + edge < 0 || top + edge < 0 || left > view.getWidth() || top > view.getHeight()) {
      return;
    }
    sink.dot(
        left / view.getWidth(), top / view.getHeight(), BIRD_SIZE, alpha << ALPHA_SHIFT | BIRD_RGB);
  }

  /** How visible the flock is, from 0 as it appears to 1 and back to 0 as it vanishes. */
  private float fade() {
    int untilEnd = FLOCK_MILLIS - ageMillis;
    return Math.min(1f, Math.min(ageMillis, untilEnd) / (float) FADE_MILLIS);
  }

  private void endFlockWhenDone() {
    if (ageMillis >= FLOCK_MILLIS) {
      isFlying = false;
      waitMillis = nextPause();
    }
  }

  /** Starts a flock over a place of woods or water in view, or waits again if there is none. */
  private void startFlock(int overshootMillis) {
    TileView map = tiles.get();
    int places = sites.measure(map, view);
    if (places == 0) {
      waitMillis = nextPause();
      return;
    }
    sites.pick(map, (int) (random.nextFloat() * places));
    float angle = random.nextFloat() * FULL_TURN;
    flight =
        new FlockFlight(
            sites.getTileX() + HALF,
            sites.getTileY() + HALF,
            (float) Math.cos(angle),
            (float) Math.sin(angle));
    isFlying = true;
    ageMillis = overshootMillis;
    endFlockWhenDone();
  }

  private void startPauseOnce() {
    if (waitMillis == Integer.MIN_VALUE) {
      waitMillis = nextPause();
    }
  }

  private int nextPause() {
    return FLOCK_PAUSE_MILLIS / 2 + (int) (random.nextFloat() * FLOCK_PAUSE_MILLIS);
  }
}
