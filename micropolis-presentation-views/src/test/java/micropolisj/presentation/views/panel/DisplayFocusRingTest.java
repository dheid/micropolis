package micropolisj.presentation.views.panel;

import static micropolisj.subsystem.platform.Snapshot.parts;
import static micropolisj.subsystem.platform.Snapshot.pixels;
import static org.assertj.core.api.Assertions.assertThat;

import com.formdev.flatlaf.FlatClientProperties;
import java.util.function.Predicate;
import javax.swing.AbstractButton;
import javax.swing.JComponent;
import org.junit.jupiter.api.Test;

/** The clickable displays show which of them has the keyboard focus. */
class DisplayFocusRingTest {

  private static int[] painted(AbstractButton button, boolean focused) {
    Predicate<JComponent> focus = component -> focused;
    button.putClientProperty(FlatClientProperties.COMPONENT_FOCUS_OWNER, focus);
    button.setSize(button.getPreferredSize());
    button.doLayout();
    return pixels(button);
  }

  @Test
  void theFocusedFundsLookDifferent() {
    AbstractButton funds = parts(new StatusPanel(), AbstractButton.class).findFirst().orElseThrow();

    assertThat(painted(funds, /* focused= */ true))
        .isNotEqualTo(painted(funds, /* focused= */ false));
  }

  @Test
  void theFocusedDemandGaugeLooksDifferent() {
    AbstractButton demand = new DemandButton(new DemandIndicator());

    assertThat(painted(demand, /* focused= */ true))
        .isNotEqualTo(painted(demand, /* focused= */ false));
  }
}
