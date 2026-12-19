package micropolisj.presentation.client.notification;

import micropolisj.foundation.view.MapSource;

/**
 * What the notification pane shows while it is open.
 *
 * @param notice the heading, the text and the place
 * @param city the map and sprites of the city, from which the front end draws the excerpt around
 *     the place
 */
public record NotificationView(Notice notice, MapSource city) {}
