package micropolisj.painter;

import static com.google.common.base.Preconditions.checkNotNull;

import java.awt.Dimension;
import java.awt.image.BufferedImage;
import micropolisj.engine.Micropolis;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.gui.dialog.BudgetPanel;
import micropolisj.gui.panel.EvaluationPane;
import micropolisj.gui.panel.GraphsPane;
import micropolisj.gui.panel.MessagesPane;
import micropolisj.gui.panel.NotificationPane;
import micropolisj.gui.render.MapSource;
import micropolisj.gui.render.OverlayMapView;
import micropolisj.playtest.picture.PictureRequest;
import micropolisj.playtest.picture.Tile;

/** The panels and dialogs of the game. */
final class PanelPicture {

  private static final Dimension GRAPHS_SIZE = new Dimension(480, 300);
  private static final Dimension ZONE_SIZE = new Dimension(400, 230);
  private static final int MESSAGES_WIDTH = 400;
  private static final int MESSAGES_HEIGHT = 32;

  private PanelPicture() {}

  static BufferedImage budget(Micropolis city) {
    BudgetPanel panel =
        new BudgetPanel(city.getBudget(), city::generateBudget, city.getSettings(), () -> {});
    BufferedImage image = Canvas.paint(panel, panel.getPreferredSize());
    panel.dispose();
    return image;
  }

  static BufferedImage evaluation(Micropolis city) {
    EvaluationPane panel =
        new EvaluationPane(
            city.getEvaluation(),
            () -> city.getSettings().getOptions().gameLevel(),
            city.getCityEvents());
    BufferedImage image = Canvas.paint(panel, panel.getPreferredSize());
    city.getCityEvents().unsubscribe(panel);
    return image;
  }

  static BufferedImage graphs(Micropolis city) {
    GraphsPane panel = new GraphsPane(city.getHistory(), city.getCityEvents());
    BufferedImage image = Canvas.paint(panel, GRAPHS_SIZE);
    city.getCityEvents().unsubscribe(panel);
    return image;
  }

  static BufferedImage zone(Micropolis city, PictureRequest request) {
    Tile tile = checkNotNull(request.mark(), "no tile to explain");
    NotificationPane panel = new NotificationPane(MapSource.from(city));
    panel.showZoneStatus(tile.x(), tile.y(), city.getZoneQuery().statusAt(tile.x(), tile.y()));
    BufferedImage image = Canvas.paint(panel, ZONE_SIZE);
    panel.dispose();
    return image;
  }

  static BufferedImage miniMap(Micropolis city, PictureRequest request) {
    OverlayMapView map = OverlayMapView.still(MapSource.from(city));
    map.setMapState(request.overlay());
    return Canvas.paint(map, map.getPreferredSize());
  }

  static BufferedImage messages(PictureRequest request) {
    MessagesPane panel = new MessagesPane();
    for (MicropolisMessage message : request.messages()) {
      panel.appendCityMessage(message);
    }
    panel.setSize(MESSAGES_WIDTH, Short.MAX_VALUE);
    int height = Math.max(MESSAGES_HEIGHT, panel.getPreferredSize().height);
    return Canvas.paint(panel, new Dimension(MESSAGES_WIDTH, height));
  }
}
