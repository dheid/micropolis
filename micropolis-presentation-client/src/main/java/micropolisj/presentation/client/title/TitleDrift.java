package micropolisj.presentation.client.title;

import lombok.With;

/**
 * The facts that decide whether the view over the title city drifts: it needs a GPU, which the
 * effects behind it need too, and stands still with reduced motion, while the game saves battery
 * and while nobody watches, so that the picture then is a still one.
 *
 * @param gpu whether the game draws with a GPU
 * @param reducedMotion whether the player asked for less motion
 * @param batterySaving whether the game saves battery
 * @param watched whether the window is in sight and in front
 */
public record TitleDrift(
    @With boolean gpu,
    @With boolean reducedMotion,
    @With boolean batterySaving,
    @With boolean watched) {

  /** Whether the view moves. */
  public boolean isDrifting() {
    return gpu && !reducedMotion && !batterySaving && watched;
  }
}
