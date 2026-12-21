package micropolisj.presentation.client.setting;

/** What an effect does with a graphics card. */
public enum GpuUse {
  /** The effect is drawn the same way with and without a GPU. */
  NOT_USED,
  /** A GPU draws the effect better (a blurred shadow, clouds); without one it is drawn simply. */
  IMPROVES,
  /** The effect is a shader and is left out without a GPU. */
  REQUIRED
}
