package micropolisj.presentation.client.history;

import java.util.Random;
import micropolisj.foundation.map.TileView;
import micropolisj.gameplay.City;

/** The map of a kept moment, for a picture of it. */
public final class MomentPreview {

  private MomentPreview() {}

  public static TileView tiles(Moment moment) {
    // a city that is thrown away, so that looking changes nothing in the one played
    City city = new City(new Random(0));
    city.getStorage().getCheckpoints().restore(moment.checkpoint());
    return city.getMapSource().tiles();
  }
}
