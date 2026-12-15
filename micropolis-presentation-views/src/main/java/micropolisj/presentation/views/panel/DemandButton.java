package micropolisj.presentation.views.panel;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Insets;
import javax.swing.JButton;

/** The demand gauge as a button; its focus ring is drawn around the gauge. */
public final class DemandButton extends JButton {
  private static final long serialVersionUID = 1L;

  public DemandButton(DemandIndicator gauge) {
    super();
    setLayout(new BorderLayout());
    add(gauge);
    DisplayButton.prepare(this, "main.demand_tooltip");
    getAccessibleContext().setAccessibleName(STRINGS.getString("main.demand_accessible"));
  }

  // a button asks its look for the size of its text, which would ignore the gauge
  @Override
  public Dimension getPreferredSize() {
    Insets insets = getInsets();
    Dimension size = getComponent(0).getPreferredSize();
    return new Dimension(
        size.width + insets.left + insets.right, size.height + insets.top + insets.bottom);
  }

  @Override
  public Dimension getMinimumSize() {
    return getPreferredSize();
  }

  @Override
  public Dimension getMaximumSize() {
    return getPreferredSize();
  }
}
