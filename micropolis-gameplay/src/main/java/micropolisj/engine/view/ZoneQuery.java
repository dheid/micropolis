package micropolisj.engine.view;

import micropolisj.engine.ZoneStatus;

/** What the query tool tells about a tile. */
@FunctionalInterface
public interface ZoneQuery {

  ZoneStatus statusAt(int xpos, int ypos);
}
