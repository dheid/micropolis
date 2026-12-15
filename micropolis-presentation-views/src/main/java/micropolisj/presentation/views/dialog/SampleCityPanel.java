package micropolisj.presentation.views.dialog;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import micropolisj.foundation.view.MapSource;
import micropolisj.presentation.client.sample.SampleCity;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.platform.Spacing;
import micropolisj.subsystem.platform.ThemeLineBorder;
import micropolisj.subsystem.render.OverlayMapView;

/**
 * The list of sample cities with a preview and a description of the selected one. Free of window
 * code, so it can be tested without a display.
 */
public final class SampleCityPanel extends JPanel {
  private static final long serialVersionUID = 1L;
  private static final String CANCEL_ACTION = "cancel";
  private static final int SPACING = 8;
  private static final int DOUBLE_CLICK = 2;
  private static final int VISIBLE_CITIES = 12;

  /** Width of the description, so that long texts wrap instead of widening the window. */
  private static final int TEXT_WIDTH = 320;

  private final transient Function<SampleCity, MapSource> previews;
  private final JList<SampleCity> list = new JList<>(SampleCity.values());
  private final JPanel preview = new JPanel(new BorderLayout());
  private final JLabel description = new JLabel();
  private final JButton openButton = new JButton(GuiStrings.STRINGS.getString("samples.open"));

  /**
   * @param previews the map of each sample city
   * @param onOpen receives the city the player wants to play
   * @param onCancel called when the player leaves without opening one
   */
  public SampleCityPanel(
      Function<SampleCity, MapSource> previews, Consumer<SampleCity> onOpen, Runnable onCancel) {
    super(new BorderLayout(Spacing.length(SPACING), Spacing.length(SPACING)));
    this.previews = previews;
    setBorder(Spacing.border(SPACING, 2 * SPACING, SPACING, 2 * SPACING));

    list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    list.setVisibleRowCount(VISIBLE_CITIES);
    DefaultListCellRenderer titles = new DefaultListCellRenderer();
    list.setCellRenderer((shown, city, index, selected, focused) ->
        titles.getListCellRendererComponent(shown, city.getTitle(), index, selected, focused));
    list.getAccessibleContext().setAccessibleName(GuiStrings.STRINGS.getString("samples.list"));
    list.addListSelectionListener(evt -> showSelected());
    list.addMouseListener(
        new MouseAdapter() {
          @Override
          public void mouseClicked(MouseEvent e) {
            if (e.getClickCount() == DOUBLE_CLICK) {
              openButton.doClick();
            }
          }
        });
    add(new JScrollPane(list), BorderLayout.LINE_START);

    JPanel details = new JPanel(new BorderLayout(0, Spacing.length(SPACING)));
    details.add(preview, BorderLayout.CENTER);
    details.add(description, BorderLayout.PAGE_END);
    add(details, BorderLayout.CENTER);

    openButton.addActionListener(evt -> onOpen.accept(list.getSelectedValue()));
    add(footer(onCancel), BorderLayout.PAGE_END);
    bindEscape(this, onCancel);
    list.setSelectedIndex(0);
  }

  private Box footer(Runnable onCancel) {
    JButton cancel = new JButton(GuiStrings.STRINGS.getString("welcome.cancel"));
    cancel.addActionListener(evt -> onCancel.run());

    Box footer = new Box(BoxLayout.LINE_AXIS);
    footer.add(Box.createHorizontalGlue());
    footer.add(openButton);
    footer.add(Box.createHorizontalStrut(Spacing.length(SPACING)));
    footer.add(cancel);
    return footer;
  }

  private static void bindEscape(JComponent panel, Runnable onCancel) {
    panel
        .getInputMap(WHEN_IN_FOCUSED_WINDOW)
        .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), CANCEL_ACTION);
    panel
        .getActionMap()
        .put(
            CANCEL_ACTION,
            new AbstractAction() {
              private static final long serialVersionUID = 1L;

              @Override
              public void actionPerformed(ActionEvent evt) {
                onCancel.run();
              }
            });
  }

  private void showSelected() {
    SampleCity sample = list.getSelectedValue();
    if (sample == null) {
      return;
    }
    OverlayMapView map = OverlayMapView.still(previews.apply(sample));
    map.setBorder(ThemeLineBorder.rounded());
    map.getAccessibleContext()
        .setAccessibleName(GuiStrings.STRINGS.getString("welcome.map_preview"));
    preview.removeAll();
    preview.add(map, BorderLayout.CENTER);
    preview.revalidate();
    preview.repaint();
    description.setText(
        "<html><body width=" + Spacing.length(TEXT_WIDTH) + ">" + sample.description());
  }

  /** Makes Open the default button of {@code rootPane}, so that Enter opens the selected city. */
  public void makeOpenTheDefaultButtonOf(JRootPane rootPane) {
    rootPane.setDefaultButton(openButton);
  }

  /** Moves the keyboard focus to the list, so that the arrow keys choose a city. */
  public void focusList() {
    list.requestFocusInWindow();
  }
}
