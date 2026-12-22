package micropolisj.presentation.client.pie;

import static micropolisj.gameplay.tool.MicropolisTool.AIRPORT;
import static micropolisj.gameplay.tool.MicropolisTool.BULLDOZER;
import static micropolisj.gameplay.tool.MicropolisTool.CHALK;
import static micropolisj.gameplay.tool.MicropolisTool.COMMERCIAL;
import static micropolisj.gameplay.tool.MicropolisTool.ERASER;
import static micropolisj.gameplay.tool.MicropolisTool.FIRE;
import static micropolisj.gameplay.tool.MicropolisTool.INDUSTRIAL;
import static micropolisj.gameplay.tool.MicropolisTool.MUSEUM;
import static micropolisj.gameplay.tool.MicropolisTool.NUCLEAR;
import static micropolisj.gameplay.tool.MicropolisTool.PARK;
import static micropolisj.gameplay.tool.MicropolisTool.POLICE;
import static micropolisj.gameplay.tool.MicropolisTool.POWERPLANT;
import static micropolisj.gameplay.tool.MicropolisTool.QUERY;
import static micropolisj.gameplay.tool.MicropolisTool.RAIL;
import static micropolisj.gameplay.tool.MicropolisTool.RESIDENTIAL;
import static micropolisj.gameplay.tool.MicropolisTool.ROADS;
import static micropolisj.gameplay.tool.MicropolisTool.SEAPORT;
import static micropolisj.gameplay.tool.MicropolisTool.SOLAR;
import static micropolisj.gameplay.tool.MicropolisTool.STADIUM;
import static micropolisj.gameplay.tool.MicropolisTool.WIND;
import static micropolisj.gameplay.tool.MicropolisTool.WIRE;

import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import micropolisj.gameplay.tool.MicropolisTool;

/**
 * The three pie menus of the original, their slots counterclockwise from the angle of the first one
 * (in degrees, 0 is to the right).
 */
@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum PieKind {
  /** Zoning, query and the services. */
  ZONE(270, 27),
  /** The large buildings and parks. */
  BUILD(270, 32),
  /** The first menu, with the lines and the bulldozer and the way to the two others. */
  TOOL(0, 64);

  private static final List<PieSlot> MODERN_BUILDINGS =
      ImmutableList.of(
          PieSlot.tool(WIND, 34, 34, 0, 0),
          PieSlot.tool(SOLAR, 34, 34, 0, 0),
          PieSlot.tool(MUSEUM, 34, 34, 0, 0));

  private final int startAngle;
  private final int radius;

  /** The entries of the menu with the modern tools that {@code offers} lets through. */
  public List<PieSlot> slots(Predicate<MicropolisTool> offers) {
    List<PieSlot> slots = new ArrayList<>(slots());
    if (this == BUILD) {
      // beside the power plants; the menu of the original stays as it is without the rules
      MODERN_BUILDINGS.stream().filter(slot -> offers.test(slot.tool())).forEach(slots::add);
    }
    return ImmutableList.copyOf(slots);
  }

  /** The entries of the menu, counterclockwise. */
  public List<PieSlot> slots() {
    return switch (this) {
      case ZONE ->
          ImmutableList.of(
              PieSlot.tool(QUERY, 34, 34, 0, 5),
              PieSlot.tool(POLICE, 34, 34, 4, -10),
              PieSlot.tool(INDUSTRIAL, 34, 50, 4, 25),
              PieSlot.tool(COMMERCIAL, 34, 50, 0, -5),
              PieSlot.tool(RESIDENTIAL, 34, 50, -4, 25),
              PieSlot.tool(FIRE, 34, 34, -4, -10));
      case BUILD ->
          ImmutableList.of(
              PieSlot.tool(AIRPORT, 58, 58, 0, 7),
              PieSlot.tool(NUCLEAR, 42, 42, 11, -10),
              PieSlot.tool(SEAPORT, 42, 42, 0, 14),
              PieSlot.tool(PARK, 34, 34, 0, -5),
              PieSlot.tool(STADIUM, 42, 42, 0, 14),
              PieSlot.tool(POWERPLANT, 42, 42, -11, -10));
      case TOOL ->
          ImmutableList.of(
              PieSlot.tool(ROADS, 56, 24, -4, 0),
              PieSlot.tool(BULLDOZER, 34, 34, 5, 17),
              PieSlot.submenu(ZONE),
              PieSlot.tool(WIRE, 34, 34, -4, 17),
              PieSlot.tool(RAIL, 56, 24, 4, 0),
              PieSlot.tool(CHALK, 34, 34, -4, -17),
              PieSlot.submenu(BUILD),
              PieSlot.tool(ERASER, 34, 34, 4, -17));
    };
  }
}
