package micropolisj.presentation.client.setting;

import static com.google.common.base.Preconditions.checkNotNull;

/**
 * What the player saved in the settings.
 *
 * @param options the edited options
 * @param showHintsAgain whether the hints the player has read are to be shown again
 */
public record SettingsChoice(GameOptions options, boolean showHintsAgain) {

  public SettingsChoice {
    checkNotNull(options, "options");
  }
}
