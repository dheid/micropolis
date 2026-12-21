package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import micropolisj.presentation.client.setting.EffectQuality;
import micropolisj.presentation.client.text.GuiStrings;
import org.junit.jupiter.api.Test;

class StepDownNoticeTest {
  private final List<String> messages = new ArrayList<>();
  private final StepDownNotice notice = new StepDownNotice(messages::add);

  @Test
  void tellsThePlayerTheQualityTheGameSteppedDownTo() {
    notice.accept(EffectQuality.LOW);

    assertThat(messages)
        .containsExactly(
            MessageFormat.format(
                GuiStrings.STRINGS.getString("effects.stepped_down"),
                GuiStrings.STRINGS.getString("settings.effect_quality.LOW")));
  }

  @Test
  void tellsItOnlyOncePerSession() {
    notice.accept(EffectQuality.LOW);
    notice.accept(EffectQuality.OFF);

    assertThat(messages).hasSize(1);
  }
}
