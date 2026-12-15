package micropolisj.presentation.views.panel;

import static micropolisj.subsystem.platform.Snapshot.parts;
import static micropolisj.subsystem.platform.Snapshot.pixels;
import static org.assertj.core.api.Assertions.assertThat;

import com.formdev.flatlaf.FlatClientProperties;
import java.util.Random;
import java.util.function.Predicate;
import javax.swing.JComponent;
import javax.swing.JToggleButton;
import micropolisj.gameplay.City;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.Test;

/** Icon buttons show which of them has the keyboard focus. */
class FocusIndicatorTest {

  private static int[] painted(JToggleButton button, boolean focused) {
    Predicate<JComponent> focus = component -> focused;
    button.putClientProperty(FlatClientProperties.COMPONENT_FOCUS_OWNER, focus);
    return pixels(button);
  }

  @Test
  void aFocusedToolButtonLooksDifferent() {
    JToggleButton tool =
        parts(new ToolPalette(selected -> {}), JToggleButton.class).findFirst().orElseThrow();

    assertThat(painted(tool, /* focused= */ true))
        .isNotEqualTo(painted(tool, /* focused= */ false));
  }

  @Test
  void aFocusedGraphButtonLooksDifferent() {
    JToggleButton data =
        parts(CityPanels.graphsPane(new City(new Random(3))), JToggleButton.class)
            .filter(button -> button.getIcon() != null)
            .findFirst()
            .orElseThrow();

    assertThat(painted(data, /* focused= */ true))
        .isNotEqualTo(painted(data, /* focused= */ false));
  }
}
