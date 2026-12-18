package micropolisj.presentation.views.panel;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.Cursor;
import java.awt.Insets;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.JComponent;
import org.junit.jupiter.api.Test;

class DisplayButtonLookTest {
  private final AbstractButton demand = new DemandButton(new DemandIndicator());

  @Test
  void theDemandGaugeIsReachedWithTheKeyboard() {
    assertThat(List.of(demand)).allMatch(Component::isFocusable);
  }

  @Test
  void aClickDoesNotTakeTheFocusFromTheMap() {
    assertThat(List.of(demand)).noneMatch(JComponent::isRequestFocusEnabled);
  }

  @Test
  void theCursorShowsThatTheDemandGaugeCanBeClicked() {
    assertThat(List.of(demand))
        .allMatch(display -> display.getCursor().getType() == Cursor.HAND_CURSOR);
  }

  @Test
  void theScreenReaderHearsTheActionOfTheDemand() {
    assertThat(demand.getAccessibleContext().getAccessibleName())
        .isEqualTo(STRINGS.getString("main.demand_accessible"));
  }

  @Test
  void theDemandGaugeKeepsItsSize() {
    DemandIndicator gauge = new DemandIndicator();
    DemandButton button = new DemandButton(gauge);
    button.setSize(button.getPreferredSize());
    button.doLayout();

    assertThat(gauge.getSize()).isEqualTo(gauge.getPreferredSize());
  }

  // the margin of a button would move the displays from where they were
  @Test
  void keepsNoRoomAroundTheDemandGauge() {
    assertThat(List.of(demand))
        .extracting(AbstractButton::getMargin)
        .containsOnly(new Insets(0, 0, 0, 0));
  }
}
