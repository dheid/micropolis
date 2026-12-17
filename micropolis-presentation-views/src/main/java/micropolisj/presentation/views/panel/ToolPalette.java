package micropolisj.presentation.views.panel;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.client.tool.ToolSelection;
import micropolisj.subsystem.platform.PixelArt;
import micropolisj.subsystem.platform.Spacing;
import org.jspecify.annotations.Nullable;

/** The tool bar with the building tools; shows name and cost of the selected one. */
public final class ToolPalette extends JToolBar implements ToolSelection {
  private static final long serialVersionUID = 1L;

  private static final List<List<MicropolisTool>> ROWS =
      List.of(
          List.of(MicropolisTool.BULLDOZER, MicropolisTool.WIRE, MicropolisTool.PARK),
          List.of(MicropolisTool.ROADS, MicropolisTool.RAIL),
          List.of(MicropolisTool.RESIDENTIAL, MicropolisTool.COMMERCIAL, MicropolisTool.INDUSTRIAL),
          List.of(MicropolisTool.FIRE, MicropolisTool.QUERY, MicropolisTool.POLICE),
          List.of(MicropolisTool.POWERPLANT, MicropolisTool.NUCLEAR),
          List.of(MicropolisTool.STADIUM, MicropolisTool.SEAPORT),
          List.of(MicropolisTool.AIRPORT));

  private final Map<MicropolisTool, JToggleButton> buttons = new EnumMap<>(MicropolisTool.class);
  private final JLabel name = new JLabel(" ");
  private final JLabel cost = new JLabel(" ");
  private final transient Consumer<@Nullable MicropolisTool> onSelect;
  private @Nullable MicropolisTool current;

  public ToolPalette(Consumer<@Nullable MicropolisTool> onSelect) {
    super(STRINGS.getString("main.tools_caption"), VERTICAL);
    this.onSelect = onSelect;
    setFloatable(false);
    setRollover(false);

    JPanel grid = new JPanel(new GridBagLayout());
    add(grid);

    // the tools start at the top, the name and the cost of the chosen one follow below them
    GridBagConstraints constraints = new GridBagConstraints();
    constraints.gridx = 0;
    constraints.gridy = 0;
    constraints.anchor = GridBagConstraints.PAGE_START;
    constraints.weightx = 1.0;
    for (List<MicropolisTool> tools : ROWS) {
      grid.add(row(tools), constraints);
      constraints.gridy++;
    }

    constraints.insets = Spacing.insets(12, 0, 0, 0);
    grid.add(name, constraints);

    constraints.gridy++;
    constraints.insets = Spacing.insets(0, 0, 0, 0);
    grid.add(cost, constraints);

    // glue that aligns everything to the top
    constraints.gridy++;
    constraints.weighty = 1.0;
    grid.add(new JLabel(), constraints);
  }

  private Box row(List<MicropolisTool> tools) {
    Box row = new Box(BoxLayout.LINE_AXIS);
    tools.forEach(tool -> row.add(button(tool)));
    return row;
  }

  private JToggleButton button(MicropolisTool tool) {
    String key = "tool." + tool.name();
    String icon =
        text(
            key + ".icon",
            "/game-images/icons/" + tool.name().toLowerCase(Locale.ENGLISH) + ".png");
    JToggleButton button = new JToggleButton();
    button.setIcon(icon(text(key + ".flat_icon", icon)));
    button.setSelectedIcon(icon(text(key + ".selected_icon", icon)));
    button.setToolTipText(text(key + ".tip", tool.name()));
    button.getAccessibleContext().setAccessibleName(text(key + ".name", tool.name()));
    button.setMargin(Spacing.insets(0, 0, 0, 0));
    FocusRing.only(button);
    button.addActionListener(evt -> select(tool));
    buttons.put(tool, button);
    return button;
  }

  private static Icon icon(String resource) {
    return PixelArt.icon(new ImageIcon(ToolPalette.class.getResource(resource)));
  }

  @Override
  public @Nullable MicropolisTool selected() {
    return current;
  }

  @Override
  public void select(@Nullable MicropolisTool tool) {
    current = tool;
    buttons.forEach((each, button) -> button.setSelected(each == tool));
    name.setText(tool == null ? " " : text("tool." + tool.name() + ".name", tool.name()));
    int price = tool == null ? 0 : tool.getCost();
    cost.setText(price == 0 ? " " : GameFormats.funds(price));
    onSelect.accept(tool);
  }

  private static String text(String key, String fallback) {
    return STRINGS.containsKey(key) ? STRINGS.getString(key) : fallback;
  }
}
