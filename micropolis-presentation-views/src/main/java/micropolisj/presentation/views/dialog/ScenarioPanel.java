package micropolisj.presentation.views.dialog;

import java.awt.BorderLayout;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.MessageFormat;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.presentation.client.scenario.ShippedScenario;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.platform.Spacing;
import micropolisj.subsystem.platform.ThemeLineBorder;
import micropolisj.subsystem.render.OverlayMapView;

/**
 * The list of scenarios with the city, the facts and the briefing of the selected one. Free of
 * window code, so it can be tested without a display.
 */
public final class ScenarioPanel extends JPanel {
  private static final long serialVersionUID = 1L;
  private static final int SPACING = 8;
  private static final int DOUBLE_CLICK = 2;

  /** Width of the briefing, so that long texts wrap instead of widening the window. */
  private static final int TEXT_WIDTH = 320;

  private final transient Function<Scenario, MapSource> previews;
  private final JList<Scenario> list = new JList<>(Scenario.values());
  private final JPanel preview = new JPanel(new BorderLayout());
  private final JLabel facts = new JLabel();
  private final JLabel briefing = new JLabel();
  private final JButton startButton = new JButton(GuiStrings.STRINGS.getString("scenarios.open"));

  /**
   * @param previews the map of each scenario, as it starts
   * @param onStart receives the scenario the player wants to play
   * @param onCancel called when the player leaves without starting one
   */
  public ScenarioPanel(
      Function<Scenario, MapSource> previews, Consumer<Scenario> onStart, Runnable onCancel) {
    super(new BorderLayout(Spacing.length(SPACING), Spacing.length(SPACING)));
    this.previews = previews;
    setBorder(Spacing.border(SPACING, 2 * SPACING, SPACING, 2 * SPACING));

    list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    list.setVisibleRowCount(Scenario.values().length);
    DefaultListCellRenderer titles = new DefaultListCellRenderer();
    list.setCellRenderer((shown, scenario, index, selected, focused) ->
        titles.getListCellRendererComponent(shown, scenario.getTitle(), index, selected, focused));
    list.getAccessibleContext().setAccessibleName(GuiStrings.STRINGS.getString("scenarios.list"));
    list.addListSelectionListener(evt -> showSelected());
    list.addMouseListener(
        new MouseAdapter() {
          @Override
          public void mouseClicked(MouseEvent e) {
            if (e.getClickCount() == DOUBLE_CLICK) {
              startButton.doClick();
            }
          }
        });
    add(new JScrollPane(list), BorderLayout.LINE_START);

    JPanel details = new JPanel(new BorderLayout(0, Spacing.length(SPACING)));
    details.add(preview, BorderLayout.CENTER);
    details.add(texts(), BorderLayout.PAGE_END);
    add(details, BorderLayout.CENTER);

    startButton.addActionListener(evt -> onStart.accept(list.getSelectedValue()));
    add(footer(onCancel), BorderLayout.PAGE_END);
    registerKeyboardAction(
        evt -> onCancel.run(),
        KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
        WHEN_IN_FOCUSED_WINDOW);
    list.setSelectedIndex(0);
  }

  private Box texts() {
    Box texts = new Box(BoxLayout.PAGE_AXIS);
    facts.setAlignmentX(LEFT_ALIGNMENT);
    briefing.setAlignmentX(LEFT_ALIGNMENT);
    texts.add(facts);
    texts.add(Box.createVerticalStrut(Spacing.length(SPACING)));
    texts.add(briefing);
    return texts;
  }

  private Box footer(Runnable onCancel) {
    JButton cancel = new JButton(GuiStrings.STRINGS.getString("welcome.cancel"));
    cancel.addActionListener(evt -> onCancel.run());

    Box footer = new Box(BoxLayout.LINE_AXIS);
    footer.add(Box.createHorizontalGlue());
    footer.add(startButton);
    footer.add(Box.createHorizontalStrut(Spacing.length(SPACING)));
    footer.add(cancel);
    return footer;
  }

  private void showSelected() {
    Scenario scenario = list.getSelectedValue();
    if (scenario == null) {
      return;
    }
    OverlayMapView map = OverlayMapView.still(previews.apply(scenario));
    map.setBorder(ThemeLineBorder.rounded());
    map.getAccessibleContext()
        .setAccessibleName(GuiStrings.STRINGS.getString("welcome.map_preview"));
    preview.removeAll();
    preview.add(map, BorderLayout.CENTER);
    preview.revalidate();
    preview.repaint();
    facts.setText(wrapped(factsOf(scenario) + "<br>" + goalOf(scenario)));
    briefing.setText(wrapped(ShippedScenario.briefing(scenario)));
  }

  /** The year the scenario starts in, the funds it starts with and the years the player has. */
  private static String factsOf(Scenario scenario) {
    return MessageFormat.format(
        GuiStrings.STRINGS.getString("scenarios.facts"),
        scenario.getStartYear(),
        GameFormats.funds(scenario.getStartFunds()),
        scenario.getDeadlineYears());
  }

  /** What the city must have achieved by the deadline. */
  private static String goalOf(Scenario scenario) {
    return GuiStrings.STRINGS.getString("scenarios.goal." + scenario.getGoal().name());
  }

  /** Wraps a text to the width of the column, so that a long text does not widen the window. */
  private static String wrapped(String text) {
    return "<html><body width=" + Spacing.length(TEXT_WIDTH) + ">" + text;
  }

  /** Makes Start the default button of {@code rootPane}, so that Enter starts the scenario. */
  public void makeStartTheDefaultButtonOf(JRootPane rootPane) {
    rootPane.setDefaultButton(startButton);
  }

  /** Moves the keyboard focus to the list, so that the arrow keys choose a scenario. */
  public void focusList() {
    list.requestFocusInWindow();
  }
}
