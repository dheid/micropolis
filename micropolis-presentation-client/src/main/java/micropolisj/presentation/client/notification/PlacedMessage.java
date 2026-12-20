package micropolisj.presentation.client.notification;

import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;

/** A city message that happened at a place, to which the player can jump. */
public record PlacedMessage(MicropolisMessage message, CityLocation place) {

  /** Keeps a copy of the place, because a location can be moved. */
  public PlacedMessage {
    place = new CityLocation(place.getX(), place.getY());
  }

  @Override
  public CityLocation place() {
    return new CityLocation(place.getX(), place.getY());
  }
}
