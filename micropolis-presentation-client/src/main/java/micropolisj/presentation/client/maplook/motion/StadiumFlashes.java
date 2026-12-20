package micropolisj.presentation.client.maplook.motion;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.function.Supplier;
import java.util.random.RandomGenerator;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileView;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.particle.ParticleSink;
import micropolisj.presentation.client.particle.ParticleSource;

/**
 * Camera flashes in the stands of the stadiums in view that show a game. The time is cut into slots
 * of {@link #SLOT_MILLIS}, and at the start of each slot a stadium flashes with a chance of three
 * in four: a white dot at a random place of the stands, shown until the next frame. A stadium
 * flashes in no more than one slot in a row and never more than {@link #FLASHES_PER_SECOND} times
 * in a second, which keeps WCAG 2.3.1, and a flash is a few pixels, never the whole tile. The game
 * counts as shown while the animated tile of the football game stands on the map, which the engine
 * puts there while the stadium is full. At most {@link #MAX_STADIUMS} stadiums, the nearest to the
 * middle of the view, flash. It reads the city and never changes it, so the simulation is the same
 * with or without flashes (AGENTS.md 6.1), and it allocates nothing after its construction.
 */
@RequiredArgsConstructor
public final class StadiumFlashes implements ParticleSource {
  /**
   * The length of a slot, so that a second holds at most {@link #FLASHES_PER_SECOND} of its starts.
   */
  public static final int SLOT_MILLIS = 334;

  /** The most flashes a stadium makes in a second. */
  public static final int FLASHES_PER_SECOND = 3;

  /** The most stadiums that flash at a time. */
  public static final int MAX_STADIUMS = 6;

  /** The size of a flash in tile pixels, where 16 is one tile. */
  static final float FLASH_SIZE = 2;

  private static final int WHITE = 0xFFFFFFFF;

  /** How many images the loop of the football game has. */
  private static final int GAME_IMAGES = 8;

  /** The stands of a stadium reach this many tiles left of the football tile and 1 above it. */
  private static final int STANDS_LEFT = 2;

  private static final int STANDS_TOP = 1;

  /** The stands are as wide and as high as a stadium, in tiles. */
  private static final int STANDS_TILES = 4;

  private static final float CHANCE = 0.75f;
  private static final float SIXTEENTHS = 16f;
  private static final int PHASE_PER_COLUMN = 37;
  private static final int PHASE_PER_ROW = 91;

  /** The tiles of the city at the time, and the part of them that the view shows. */
  private final Supplier<? extends TileView> tiles;

  private final MapView view;
  private final RandomGenerator random;
  private final TilesInView inView = new TilesInView();
  private final NearestChimneys games = new NearestChimneys(MAX_STADIUMS);
  private final float[] flashX = new float[MAX_STADIUMS];
  private final float[] flashY = new float[MAX_STADIUMS];
  private int flashCount;
  private long elapsed;

  @Override
  public void advance(int millis) {
    checkArgument(millis >= 0, "Time %s", millis);
    flashCount = 0;
    findGames();
    for (int i = 0; i < games.getSize(); i++) {
      flashAtSlotStart(games.tileX(i), games.tileY(i), millis);
    }
    elapsed += millis;
  }

  /** Gives each flash that is in view, at its place in parts of the view. */
  @Override
  public void forEach(ParticleSink sink) {
    if (view.getWidth() <= 0 || view.getHeight() <= 0) {
      return;
    }
    float edge = FLASH_SIZE * view.getTileSize() / SIXTEENTHS;
    for (int i = 0; i < flashCount; i++) {
      float left = flashX[i] * view.getTileSize() - view.getOriginX() - edge / 2;
      float top = flashY[i] * view.getTileSize() - view.getOriginY() - edge / 2;
      if (left + edge >= 0
          && top + edge >= 0
          && left <= view.getWidth()
          && top <= view.getHeight()) {
        sink.dot(left / view.getWidth(), top / view.getHeight(), FLASH_SIZE, WHITE);
      }
    }
  }

  @Override
  public boolean isSettled() {
    if (flashCount > 0) {
      return false;
    }
    TileView map = tiles.get();
    inView.measure(map, view, 0);
    return !inView.anyTile(map, StadiumFlashes::isGame);
  }

  /** Checks whether the tile is an image of the football game, which a full stadium shows. */
  static boolean isGame(int tile) {
    return tile >= TileConstants.FOOTBALLGAME1 && tile < TileConstants.FOOTBALLGAME1 + GAME_IMAGES;
  }

  /** Looks for the football tiles that are in view, the nearest to its middle first. */
  private void findGames() {
    TileView map = tiles.get();
    inView.measure(map, view, 0);
    games.startAt(inView.getCenterColumn(), inView.getCenterRow());
    for (int row = inView.getFirstRow(); row <= inView.getLastRow(); row++) {
      for (int column = inView.getFirstColumn(); column <= inView.getLastColumn(); column++) {
        if (isGame(map.getTile(column, row))) {
          games.offer(column, row);
        }
      }
    }
  }

  /** Lets the stadium flash if a slot begins in these milliseconds, by chance. */
  private void flashAtSlotStart(int column, int row, int millis) {
    long phase = Math.floorMod(column * PHASE_PER_COLUMN + row * PHASE_PER_ROW, SLOT_MILLIS);
    long before = (elapsed + phase) / SLOT_MILLIS;
    long after = (elapsed + millis + phase) / SLOT_MILLIS;
    if (after > before && random.nextFloat() < CHANCE) {
      flashX[flashCount] = column - STANDS_LEFT + random.nextFloat() * STANDS_TILES;
      flashY[flashCount] = row - STANDS_TOP + random.nextFloat() * STANDS_TILES;
      flashCount++;
    }
  }
}
