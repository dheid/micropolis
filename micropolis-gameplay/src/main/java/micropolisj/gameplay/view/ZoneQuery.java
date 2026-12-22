package micropolisj.gameplay.view;

import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.ZoneStatus;

/** What the city tells about its zones and tiles. */
public interface ZoneQuery {

  ZoneStatus statusAt(int xpos, int ypos);

  /**
   * The centers of the powered zones that no road or rail touches, row by row; empty without the
   * rule that zones need roads.
   */
  List<CityLocation> zonesWithoutRoad();
}
