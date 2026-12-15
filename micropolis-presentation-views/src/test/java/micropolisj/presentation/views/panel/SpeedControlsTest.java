package micropolisj.presentation.views.panel;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.JLabel;
import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class SpeedControlsTest {
  private final List<Speed> chosen = new ArrayList<>();
  private final SpeedControls controls = new SpeedControls(chosen::add);

  private AbstractButton button(Speed speed) {
    return Arrays.stream(controls.getComponents())
        .filter(AbstractButton.class::isInstance)
        .map(AbstractButton.class::cast)
        .filter(button -> speed.name().equals(button.getActionCommand()))
        .findFirst()
        .orElseThrow();
  }

  private String caption() {
    return Arrays.stream(controls.getComponents())
        .filter(JLabel.class::isInstance)
        .map(component -> ((JLabel) component).getText())
        .findFirst()
        .orElseThrow();
  }

  @ParameterizedTest
  @EnumSource(Speed.class)
  void choosesTheSpeedWithOneClick(Speed speed) {
    button(speed).doClick();

    assertThat(chosen).containsExactly(speed);
  }

  @ParameterizedTest
  @EnumSource(Speed.class)
  void marksTheActiveSpeed(Speed speed) {
    controls.show(speed, /* waiting= */ false);

    assertThat(button(speed).isSelected()).isTrue();
  }

  @ParameterizedTest
  @EnumSource(Speed.class)
  void namesTheActiveSpeedInWords(Speed speed) {
    controls.show(speed, /* waiting= */ false);

    assertThat(caption()).isEqualTo(STRINGS.getString("speed." + speed.name()));
  }

  @Test
  void saysThatTheGameWaitsInsteadOfNamingTheSpeed() {
    controls.show(Speed.NORMAL, /* waiting= */ true);

    assertThat(caption()).isEqualTo(STRINGS.getString("speed.waiting"));
  }

  @Test
  void marksNoSpeedAsRunningWhileTheGameWaits() {
    controls.show(Speed.NORMAL, /* waiting= */ false);
    controls.show(Speed.NORMAL, /* waiting= */ true);

    assertThat(button(Speed.NORMAL).isSelected()).isFalse();
  }

  @Test
  void namesThePauseEvenWhileTheGameWaits() {
    controls.show(Speed.PAUSED, /* waiting= */ true);

    assertThat(caption()).isEqualTo(STRINGS.getString("speed.PAUSED"));
  }
}
