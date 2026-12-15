package micropolisj.presentation.views.panel;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.Cursor;
import java.awt.Insets;
import java.text.MessageFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import javax.swing.AbstractButton;
import javax.swing.JComponent;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.text.GameFormats;
import org.junit.jupiter.api.Test;

class DisplayButtonLookTest {
  private final StatusPanel status = new StatusPanel();
  private final AbstractButton funds = fundsOf(status);
  private final AbstractButton demand = new DemandButton(new DemandIndicator());

  private static AbstractButton fundsOf(StatusPanel panel) {
    return Arrays.stream(panel.getComponents())
        .filter(AbstractButton.class::isInstance)
        .map(AbstractButton.class::cast)
        .findFirst()
        .orElseThrow();
  }

  @Test
  void bothDisplaysAreReachedWithTheKeyboard() {
    assertThat(List.of(funds, demand)).allMatch(Component::isFocusable);
  }

  @Test
  void aClickDoesNotTakeTheFocusFromTheMap() {
    assertThat(List.of(funds, demand)).noneMatch(JComponent::isRequestFocusEnabled);
  }

  @Test
  void theCursorShowsThatTheDisplaysCanBeClicked() {
    assertThat(List.of(funds, demand))
        .allMatch(display -> display.getCursor().getType() == Cursor.HAND_CURSOR);
  }

  @Test
  void theTooltipNamesTheActionOfTheFunds() {
    assertThat(funds.getToolTipText()).isEqualTo(STRINGS.getString("main.funds_tooltip"));
  }

  @Test
  void theScreenReaderHearsTheFundsAndTheAction() {
    City city = new City(new Random(1));
    city.getBudget().setTotalFunds(1234);
    status.showFunds(city.getBudget());

    assertThat(funds.getAccessibleContext().getAccessibleName())
        .isEqualTo(
            MessageFormat.format(
                STRINGS.getString("main.funds_accessible"), GameFormats.funds(1234)));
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
  void keepsNoRoomAroundTheDisplays() {
    assertThat(List.of(funds, demand))
        .extracting(AbstractButton::getMargin)
        .containsOnly(new Insets(0, 0, 0, 0));
  }
}
