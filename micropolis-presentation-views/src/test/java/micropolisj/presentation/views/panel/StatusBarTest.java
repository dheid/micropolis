package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.awt.Dimension;
import micropolisj.subsystem.platform.Spacing;
import org.junit.jupiter.api.Test;

/** The bar above the map. */
class StatusBarTest {

  private final DemandButton demand = new DemandButton(new DemandIndicator());
  private final SpeedControls speed = new SpeedControls(chosen -> {});
  private final StatusBar bar = new StatusBar(demand, new StatusPanel(), speed);

  private void layOut(int width) {
    bar.setSize(new Dimension(width, bar.getPreferredSize().height));
    bar.doLayout();
  }

  @Test
  void putsTheSpeedControlsAtTheRightEnd() {
    layOut(1280);

    assertThat(speed.getX() + speed.getWidth()).isCloseTo(1280, within(Spacing.length(12)));
  }

  @Test
  void putsTheDemandIndicatorAtTheLeftEnd() {
    layOut(1280);

    assertThat(demand.getX()).isCloseTo(0, within(Spacing.length(12)));
  }
}
