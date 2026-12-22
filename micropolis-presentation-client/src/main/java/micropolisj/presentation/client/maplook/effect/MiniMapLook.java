package micropolisj.presentation.client.maplook.effect;

import micropolisj.presentation.client.maplook.light.DayLight;
import micropolisj.presentation.client.maplook.light.DayPhase;
import micropolisj.presentation.client.maplook.light.LightMix;

/**
 * How the small map is lit in the modern mode: the tint of the large map, in a weaker version so
 * that the small map stays readable at night, as the factors the shader multiplies the three color
 * channels by. It also says whether things on the small map may move (the shimmer of the water, the
 * pulse of a disaster, the glow of the view frame).
 *
 * @param red the factor of the red channel, from 0 to 1
 * @param green the factor of the green channel, from 0 to 1
 * @param blue the factor of the blue channel, from 0 to 1
 * @param isMoving whether the small map may move: the game runs and motion is not reduced
 */
public record MiniMapLook(float red, float green, float blue, boolean isMoving) {
  /** The share of the tint of the large map that the small map takes over. */
  public static final float TINT_SHARE = 0.6f;

  /** The most that the brightness of water varies, as a share of it. */
  public static final float SHIMMER = 0.05f;

  /** The frames a second of the shimmer of the water. */
  public static final int SHIMMER_FRAMES_PER_SECOND = 10;

  private static final int WHITE = 0xFFFFFFFF;
  private static final int BYTE = 0xFF;
  private static final float WHOLE_PERMILLE = 1000f;

  /** The light of the day, which changes no color. */
  public static MiniMapLook neutral() {
    return inMiddleOf(DayPhase.DAY);
  }

  /** The light in the middle of the night. */
  public static MiniMapLook night() {
    return inMiddleOf(DayPhase.NIGHT);
  }

  /** The light of the moment {@code mix} describes. */
  public static MiniMapLook ofMix(LightMix mix) {
    MiniMapLook from = inMiddleOf(mix.from());
    MiniMapLook to = inMiddleOf(mix.to());
    float share = mix.toPermille() / WHOLE_PERMILLE;
    return new MiniMapLook(
        blended(from.red, to.red, share),
        blended(from.green, to.green, share),
        blended(from.blue, to.blue, share),
        /* isMoving= */ false);
  }

  /** The same light, with the permission to move as given. */
  public MiniMapLook withMoving(boolean moving) {
    return new MiniMapLook(red, green, blue, moving);
  }

  // the large map's tint of a white pixel is the factor of every color it applies
  private static MiniMapLook inMiddleOf(DayPhase phase) {
    int tinted = DayLight.tintOf(phase).colorOf(0, WHITE);
    return new MiniMapLook(
        weakened(tinted >> 16), weakened(tinted >> 8), weakened(tinted), /* isMoving= */ false);
  }

  private static float weakened(int channel) {
    float factor = (channel & BYTE) / (float) BYTE;
    return 1f - TINT_SHARE * (1f - factor);
  }

  private static float blended(float from, float to, float share) {
    return from + (to - from) * share;
  }
}
