package micropolisj.presentation.client.pie;

import static micropolisj.gameplay.tool.MicropolisTool.CITY_HALL;
import static micropolisj.gameplay.tool.MicropolisTool.LANDMARK;
import static micropolisj.gameplay.tool.MicropolisTool.LARGE_PARK;
import static micropolisj.gameplay.tool.MicropolisTool.MUSEUM;
import static micropolisj.gameplay.tool.MicropolisTool.SOLAR;
import static micropolisj.gameplay.tool.MicropolisTool.STAGE;
import static micropolisj.gameplay.tool.MicropolisTool.TRAIN_STATION;
import static micropolisj.gameplay.tool.MicropolisTool.WIDE_ROADS;
import static micropolisj.gameplay.tool.MicropolisTool.WIND;

import com.google.common.collect.ImmutableList;
import java.util.List;

/** The entries that the tools of the modern mode add to the build menu. */
final class ModernSlots {

  static final List<PieSlot> BUILDINGS =
      ImmutableList.of(
          PieSlot.tool(WIND, 34, 34, 0, 0),
          PieSlot.tool(SOLAR, 34, 34, 0, 0),
          PieSlot.tool(MUSEUM, 34, 34, 0, 0),
          PieSlot.tool(TRAIN_STATION, 34, 34, 0, 0),
          PieSlot.tool(STAGE, 34, 34, 0, 0),
          PieSlot.tool(LARGE_PARK, 34, 34, 0, 0),
          PieSlot.tool(CITY_HALL, 34, 34, 0, 0),
          PieSlot.tool(WIDE_ROADS, 34, 34, 0, 0),
          PieSlot.tool(LANDMARK, 34, 34, 0, 0));

  private ModernSlots() {}
}
