package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.GridBagLayout;
import java.text.MessageFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.JButton;
import javax.swing.JLabel;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.platform.Snapshot;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** The row of city-wide numbers above the map. */
class StatusPanelTest {
  private static final String NAME = "Kowloon";

  private final StatusPanel status = new StatusPanel();

  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  private List<String> labels() {
    return Snapshot.parts(status, JLabel.class).map(JLabel::getText).toList();
  }

  private JButton budgetButton() {
    return Snapshot.parts(status, JButton.class)
        .filter(button -> button.getIcon() != null)
        .findFirst()
        .orElseThrow();
  }

  @Test
  void opensTheBudgetWithItsIcon() {
    AtomicBoolean opened = new AtomicBoolean();
    status.openBudgetWith(() -> opened.set(true));

    budgetButton().doClick();

    assertThat(opened).isTrue();
  }

  @Test
  void namesTheBudgetIconForScreenReaders() {
    assertThat(budgetButton().getAccessibleContext().getAccessibleName())
        .isEqualTo(GuiStrings.STRINGS.getString("main.funds_tooltip"));
  }

  @Test
  void showsTheChangeOfTheFundsInTheLastYear() {
    status.showFunds(new FixedBudget(5000, -300));

    assertThat(labels()).contains(GameFormats.fundsPerYear(-300));
  }

  @Test
  void namesTheChangeOfTheFundsForScreenReaders() {
    status.showFunds(new FixedBudget(5000, 1200));

    assertThat(Snapshot.parts(status, JLabel.class))
        .extracting(label -> label.getAccessibleContext().getAccessibleName())
        .contains(
            MessageFormat.format(
                GuiStrings.STRINGS.getString("main.cash_flow_accessible"),
                GameFormats.fundsPerYear(1200)));
  }

  @Test
  void showsTheNameOfTheCity() {
    status.showName(Optional.of(NAME));

    assertThat(labels()).contains(NAME);
  }

  @Test
  void hidesTheNameOfANewCity() {
    status.showName(Optional.of(NAME));

    status.showName(Optional.empty());

    assertThat(Snapshot.parts(status, JLabel.class))
        .noneMatch(label -> label.isVisible() && NAME.equals(label.getText()));
  }

  @Test
  void showsEverythingInOneRow() {
    GridBagLayout layout = (GridBagLayout) status.getLayout();

    assertThat(status.getComponents())
        .extracting((Component part) -> layout.getConstraints(part).gridy)
        .containsOnly(0);
  }
}
