package micropolisj.presentation.views.panel;

import static com.google.common.base.Preconditions.checkNotNull;
import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.awt.BorderLayout;
import java.net.URL;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JScrollPane;
import lombok.Getter;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.view.MapSource;
import micropolisj.presentation.views.input.MenuKeys;
import micropolisj.subsystem.platform.PixelArt;
import micropolisj.subsystem.platform.Spacing;
import micropolisj.subsystem.platform.ThemeLineBorder;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import micropolisj.subsystem.render.OverlayMapView;

/** The overview map with its menus to choose zones and overlays, their name and the legend. */
public final class MiniMapPanel extends JPanel {
  private static final long serialVersionUID = 1L;

  private final Map<MapState, JMenuItem> items = new EnumMap<>(MapState.class);
  private final JLabel name = new JLabel();
  private final JLabel legend = new JLabel();

  /** The map itself, which takes the keys that move the view. */
  @Getter private final OverlayMapView view;

  public MiniMapPanel(MapSource city, MicropolisDrawingArea map, JScrollPane scroll) {
    super(new BorderLayout());
    setBorder(ThemeLineBorder.hairline());

    JMenuBar menuBar = new JMenuBar();
    menuBar.add(
        menu(
            "menu.zones",
            MapState.ALL,
            MapState.RESIDENTIAL,
            MapState.COMMERCIAL,
            MapState.INDUSTRIAL,
            MapState.TRANSPORT));
    menuBar.add(
        menu(
            "menu.overlays",
            MapState.POPDEN_OVERLAY,
            MapState.GROWTHRATE_OVERLAY,
            MapState.LANDVALUE_OVERLAY,
            MapState.CRIME_OVERLAY,
            MapState.POLLUTE_OVERLAY,
            MapState.TRAFFIC_OVERLAY,
            MapState.POWER_OVERLAY,
            MapState.FIRE_OVERLAY,
            MapState.POLICE_OVERLAY));

    // rows of their own, so that long translations and the legend have the whole width of the map
    JPanel caption = new JPanel(new BorderLayout());
    caption.setBorder(Spacing.border(2, 4, 2, 4));
    caption.add(name, BorderLayout.PAGE_START);
    caption.add(legend, BorderLayout.PAGE_END);

    JPanel header = new JPanel(new BorderLayout());
    header.add(menuBar, BorderLayout.PAGE_START);
    header.add(caption, BorderLayout.PAGE_END);
    add(header, BorderLayout.PAGE_START);

    view = new OverlayMapView(city);
    view.connectView(map, scroll);
    add(view, BorderLayout.CENTER);
    select(MapState.ALL);
  }

  /** Shrinks the map to {@code width} pixels, enlarged with the interface. */
  public void preferWidth(int width) {
    view.preferWidth(width);
  }

  public void setCity(MapSource city) {
    view.setCity(city);
  }

  private void select(MapState state) {
    itemOf(view.getMapState()).setSelected(false);
    itemOf(state).setSelected(true);
    view.setMapState(state);
    name.setText(itemOf(state).getText());
    showLegend(state);
  }

  private JMenuItem itemOf(MapState state) {
    return checkNotNull(items.get(state), state.name());
  }

  private JMenu menu(String key, MapState... states) {
    JMenu menu = new JMenu(STRINGS.getString(key));
    MenuKeys.apply(menu, key);
    for (MapState state : states) {
      menu.add(item(key + "." + state.name(), state));
    }
    return menu;
  }

  private JMenuItem item(String key, MapState state) {
    JMenuItem item = new JRadioButtonMenuItem(STRINGS.getString(key));
    MenuKeys.apply(item, key);
    item.addActionListener(evt -> select(state));
    items.put(state, item);
    return item;
  }

  private void showLegend(MapState state) {
    String key = "legend_image." + state.name();
    URL image =
        STRINGS.containsKey(key) ? MiniMapPanel.class.getResource(STRINGS.getString(key)) : null;
    legend.setIcon(image == null ? null : PixelArt.icon(new ImageIcon(image)));
  }
}
