package micropolisj.presentation.client.notification;

import java.util.List;
import micropolisj.foundation.map.TileView;

/**
 * What the notification pane shows while it is open.
 *
 * @param notice the heading, the text and the place
 * @param rows the table of a queried zone, empty for a message
 * @param tiles the map of the city, from which the front end draws the excerpt around the place
 */
public record NotificationView(Notice notice, List<ZoneRow> rows, TileView tiles) {
  public NotificationView {
    rows = List.copyOf(rows);
  }
}
