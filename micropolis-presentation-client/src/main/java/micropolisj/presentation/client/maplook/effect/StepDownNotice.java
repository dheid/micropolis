package micropolisj.presentation.client.maplook.effect;

import java.text.MessageFormat;
import java.util.function.Consumer;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.setting.EffectQuality;
import micropolisj.presentation.client.text.GuiStrings;

/**
 * Tells the player once per session, as a message of the message area, that the game lowered the
 * quality of the map effects by itself. The later steps of the same session say nothing more,
 * because the first message already names the setting to change.
 */
@RequiredArgsConstructor
public final class StepDownNotice implements Consumer<EffectQuality> {
  private final Consumer<String> messages;
  private boolean told;

  /** Says that the effects were reduced to the quality, unless the session heard it already. */
  @Override
  public void accept(EffectQuality quality) {
    if (told) {
      return;
    }
    told = true;
    messages.accept(
        MessageFormat.format(
            GuiStrings.STRINGS.getString("effects.stepped_down"),
            GuiStrings.STRINGS.getString("settings.effect_quality." + quality.name())));
  }
}
