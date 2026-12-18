package micropolisj.presentation.painter;

import static com.google.common.base.Preconditions.checkNotNull;

import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.util.function.Supplier;
import javax.swing.JComponent;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.economy.BudgetControl;
import micropolisj.gameplay.economy.BudgetNumbers;
import micropolisj.gameplay.evaluation.EvaluationView;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.statistics.HistoryView;
import micropolisj.gameplay.view.CityEventSource;
import micropolisj.gameplay.view.ZoneQuery;
import micropolisj.presentation.client.budget.BalanceTable;
import micropolisj.presentation.client.budget.BudgetModel;
import micropolisj.presentation.client.graph.GraphBoard;
import micropolisj.presentation.client.notification.NotificationBoard;
import micropolisj.presentation.playtest.picture.PictureRequest;
import micropolisj.presentation.playtest.picture.Tile;
import micropolisj.presentation.views.panel.EvaluationPane;
import micropolisj.presentation.views.panel.MessagesPane;
import micropolisj.subsystem.render.OverlayMapView;

/** The panels and dialogs of the game. */
final class PanelPicture {

  private static final Dimension GRAPHS_SIZE = new Dimension(480, 300);
  private static final Dimension ZONE_SIZE = new Dimension(400, 230);
  private static final int MESSAGES_WIDTH = 400;
  private static final int MESSAGES_HEIGHT = 32;

  private PanelPicture() {}

  static BufferedImage budget(BudgetControl budget, Supplier<BudgetNumbers> forecast) {
    JComponent picture =
        BudgetPicture.create(new BudgetModel(budget, forecast), BalanceTable.from(budget));
    return Canvas.paint(picture, picture.getPreferredSize());
  }

  static BufferedImage evaluation(
      EvaluationView evaluation, CitySettings settings, CityEventSource events) {
    EvaluationPane panel =
        new EvaluationPane(evaluation, () -> settings.getOptions().gameLevel(), events);
    BufferedImage image = Canvas.paint(panel, panel.getPreferredSize());
    events.unsubscribe(panel);
    return image;
  }

  static BufferedImage graphs(HistoryView history, CityEventSource events) {
    GraphBoard board = new GraphBoard(history, events);
    BufferedImage image = Canvas.paint(new GraphsPicture(board.view()), GRAPHS_SIZE);
    board.close();
    return image;
  }

  static BufferedImage zone(MapSource map, ZoneQuery zones, PictureRequest request) {
    Tile tile = checkNotNull(request.mark(), "no tile to explain");
    NotificationBoard board = new NotificationBoard(map);
    board.showZoneStatus(tile.x(), tile.y(), zones.statusAt(tile.x(), tile.y()));
    return Canvas.paint(ZonePicture.create(checkNotNull(board.getView())), ZONE_SIZE);
  }

  static BufferedImage miniMap(MapSource source, PictureRequest request) {
    OverlayMapView map = OverlayMapView.still(source);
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
