package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.JLabel;
import micropolisj.gameplay.setting.Speed;
import micropolisj.subsystem.platform.Snapshot;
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

  @Test
  void marksThePauseWhileTheGameWaits() {
    controls.show(Speed.NORMAL, /* waiting= */ true);

    assertThat(button(Speed.PAUSED).isSelected()).isTrue();
  }

  @Test
  void marksTheChosenSpeedAgainWhenThePlayerIsBack() {
    controls.show(Speed.NORMAL, /* waiting= */ true);
    controls.show(Speed.NORMAL, /* waiting= */ false);

    assertThat(button(Speed.NORMAL).isSelected()).isTrue();
  }

  @Test
  void leavesTheSpeedToThePressedButtonInsteadOfACaption() {
    assertThat(Snapshot.parts(controls, JLabel.class)).isEmpty();
  }
}
