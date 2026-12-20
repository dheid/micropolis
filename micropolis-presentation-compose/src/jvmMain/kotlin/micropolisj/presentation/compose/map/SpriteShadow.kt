package micropolisj.presentation.compose.map

/** The shadow that the flying sprites cast on the ground of the large map. */
internal enum class SpriteShadow {
  NONE,
  /** The plain shape of the sprite, for a renderer without a GPU. */
  HARD,
  /** Blurred by a shader, the more and the fainter the higher the sprite is. */
  SOFT,
}
