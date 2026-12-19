package micropolisj.presentation.client.notification;

import micropolisj.foundation.map.TileView;

/**
 * What the notification pane shows while it is open.
 *
 * @param notice the heading, the text and the place
 * @param tiles the map of the city, from which the front end draws the excerpt around the place
 */
public record NotificationView(Notice notice, TileView tiles) {}
