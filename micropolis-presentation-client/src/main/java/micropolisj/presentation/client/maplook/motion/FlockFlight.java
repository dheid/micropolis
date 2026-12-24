package micropolisj.presentation.client.maplook.motion;

/**
 * The straight line a flock flies along, from its start in the given direction, and where each bird
 * of its loose V is on the way. All places are in tiles.
 */
record FlockFlight(float startX, float startY, float directionX, float directionY) {
  /** How far each pair of birds trails behind the one in front. */
  private static final float TRAIL_TILES = 0.7f;

  /** How far each pair of birds lies beside the one in front. */
  private static final float SPREAD_TILES = 0.5f;

  /** The column of the bird when the flock has flown that part of its way. */
  float getTileX(int bird, float progress) {
    return startX + directionX * getAlong(bird, progress) - directionY * getBeside(bird);
  }

  float getTileY(int bird, float progress) {
    return startY + directionY * getAlong(bird, progress) + directionX * getBeside(bird);
  }

  private static float getAlong(int bird, float progress) {
    int rank = (bird + 1) / 2;
    return Wildlife.FLOCK_TILES * progress - rank * TRAIL_TILES;
  }

  private static float getBeside(int bird) {
    int rank = (bird + 1) / 2;
    float side = bird % 2 == 0 ? 1 : -1;
    return side * rank * SPREAD_TILES;
  }
}
