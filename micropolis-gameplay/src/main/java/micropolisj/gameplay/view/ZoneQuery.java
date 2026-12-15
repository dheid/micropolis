package micropolisj.gameplay.view;

import micropolisj.gameplay.ZoneStatus;

/** What the query tool tells about a tile. */
@FunctionalInterface
public interface ZoneQuery {

  ZoneStatus statusAt(int xpos, int ypos);
}
