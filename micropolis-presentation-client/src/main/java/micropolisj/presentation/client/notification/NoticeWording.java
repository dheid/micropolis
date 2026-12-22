package micropolisj.presentation.client.notification;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.function.Supplier;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.view.UnpoweredZones;
import micropolisj.presentation.client.text.HousingWording;
import org.jspecify.annotations.Nullable;

/**
 * Words the notice of a city message, again and again while it is open, with what was true when it
 * opened.
 */
final class NoticeWording {
  private final DisasterCauses causes;
  private int darkZones;

  private final HousingWording housing;

  NoticeWording(Supplier<GameMode> mode, HousingWording housing) {
    this.housing = checkNotNull(housing);
    this.causes = new DisasterCauses(checkNotNull(mode));
  }

  /** Takes down what the notice of the message tells about the city as it is now. */
  void opens(MicropolisMessage message, TileView tiles) {
    darkZones =
        message == MicropolisMessage.ZONES_LOST_POWER ? UnpoweredZones.centers(tiles).size() : 0;
  }

  /** The notice of the message that opened last, in the current language and mode. */
  Notice noticeOf(MicropolisMessage message, @Nullable CityLocation place) {
    return message == MicropolisMessage.ZONES_LOST_POWER
        ? NotificationModel.ofPowerOutage(place, darkZones)
        : causes.explain(message, NotificationModel.ofMessage(message, place, housing));
  }
}
