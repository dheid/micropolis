package micropolisj.presentation.client.notification;

import com.google.common.base.Preconditions;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.ZoneStatus;
import micropolisj.gameplay.event.MicropolisMessage;
import org.jspecify.annotations.Nullable;

/**
 * The state of the notification pane, whatever draws it: the notice that is open, if any, and the
 * city it is about. Call it on the UI thread only, like the views that listen to it.
 */
public final class NotificationBoard {
  private MapSource city;

  /** The open notification, or null while none is. */
  @Getter private @Nullable NotificationView view;

  private final List<Runnable> listeners = new ArrayList<>();

  public NotificationBoard(MapSource city) {
    this.city = Preconditions.checkNotNull(city);
  }

  /** Whether a notification is open. */
  public boolean isShown() {
    return view != null;
  }

  /** Closes the notification and lets go of the old city, to show notices about {@code next}. */
  public void showCity(MapSource next) {
    city = Preconditions.checkNotNull(next);
    dismiss();
  }

  /** Opens the notice of a message that has one, without a map if it has no place. */
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation place) {
    if (NotificationModel.opensNotice(message)) {
      open(NotificationModel.ofMessage(message, place), List.of());
    }
  }

  /** Opens the answer of a query about the place at {@code x}, {@code y}. */
  public void showZoneStatus(int x, int y, ZoneStatus zone) {
    open(NotificationModel.ofQuery(new CityLocation(x, y)), ZoneStatusRows.forZone(zone));
  }

  /** Closes the notification, if one is open. */
  public void dismiss() {
    view = null;
    notifyListeners();
  }

  /** Has {@code listener} called whenever the notification opens or closes; returns the undo. */
  public Runnable subscribe(Runnable listener) {
    listeners.add(listener);
    return () -> listeners.remove(listener);
  }

  private void open(Notice notice, List<ZoneRow> rows) {
    view = new NotificationView(notice, rows, city.tiles());
    notifyListeners();
  }

  private void notifyListeners() {
    for (Runnable listener : List.copyOf(listeners)) {
      listener.run();
    }
  }
}
