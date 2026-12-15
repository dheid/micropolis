package micropolisj.presentation.views.panel;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import javax.swing.AbstractButton;
import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** The buttons of the speed controls, which show a picture only. */
class SpeedButtonsTest {
  private final SpeedControls controls = new SpeedControls(speed -> {});

  private AbstractButton button(Speed speed) {
    return Arrays.stream(controls.getComponents())
        .filter(AbstractButton.class::isInstance)
        .map(AbstractButton.class::cast)
        .filter(button -> speed.name().equals(button.getActionCommand()))
        .findFirst()
        .orElseThrow();
  }

  @Test
  void tellsTheKeyInTheTooltip() {
    assertThat(button(Speed.FAST).getToolTipText())
        .isEqualTo(STRINGS.getString("speed.FAST") + " (4)");
  }

  @ParameterizedTest
  @EnumSource(Speed.class)
  void namesEveryButtonForScreenReaders(Speed speed) {
    assertThat(button(speed).getAccessibleContext().getAccessibleName())
        .isEqualTo(STRINGS.getString("speed." + speed.name()));
  }

  @ParameterizedTest
  @EnumSource(Speed.class)
  void offersTargetsOfAtLeastTwentyFourPixels(Speed speed) {
    assertThat(button(speed).getPreferredSize())
        .matches(size -> size.width >= 24 && size.height >= 24);
  }
}
