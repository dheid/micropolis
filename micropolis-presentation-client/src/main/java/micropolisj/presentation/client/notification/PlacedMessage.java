package micropolisj.presentation.client.notification;

import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import org.jspecify.annotations.Nullable;

/**
 * A place of a line of the message log, to which the player can jump.
 *
 * @param message the message whose layer of the small map shows what is there, or null if none does
 * @param place the place
 */
public record PlacedMessage(@Nullable MicropolisMessage message, CityLocation place) {

  /** Keeps a copy of the place, because a location can be moved. */
  public PlacedMessage {
    place = new CityLocation(place.getX(), place.getY());
  }

  @Override
  public CityLocation place() {
    return new CityLocation(place.getX(), place.getY());
  }
}
