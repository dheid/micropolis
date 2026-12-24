package micropolisj.presentation.client.maplook.light;

/**
 * How the sun lights the shapes of the buildings at one moment.
 *
 * @param slope how much a ray rises on its way toward the sun, for each pixel along the ground
 * @param light how much of the warm light of the low sun is added, from 0 to 1
 * @param shade how dark the shadows are, from 0 to 1 of {@link ShapedLight#MAX_SHADE}
 */
public record SunLight(float slope, float light, float shade) {
  /** Whether there is neither light nor a shadow to draw. */
  public boolean isDark() {
    return light <= 0f && shade <= 0f;
  }
}
