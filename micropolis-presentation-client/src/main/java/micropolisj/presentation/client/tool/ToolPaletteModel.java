package micropolisj.presentation.client.tool;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.text.GameFormats;
import org.jspecify.annotations.Nullable;

/**
 * What the tool palette shows: the building tools in rows, the chosen one and its price. A front
 * end subscribes and shows them again after every choice. {@code onSelect} hears of every choice.
 */
@RequiredArgsConstructor
public final class ToolPaletteModel implements ToolSelection {
  private static final List<List<MicropolisTool>> TOOL_ROWS =
      List.of(
          List.of(MicropolisTool.BULLDOZER, MicropolisTool.WIRE, MicropolisTool.PARK),
          List.of(MicropolisTool.ROADS, MicropolisTool.RAIL),
          List.of(MicropolisTool.CHALK, MicropolisTool.ERASER),
          List.of(MicropolisTool.RESIDENTIAL, MicropolisTool.COMMERCIAL, MicropolisTool.INDUSTRIAL),
          List.of(MicropolisTool.FIRE, MicropolisTool.QUERY, MicropolisTool.POLICE),
          List.of(MicropolisTool.POWERPLANT, MicropolisTool.NUCLEAR),
          List.of(MicropolisTool.STADIUM, MicropolisTool.SEAPORT),
          List.of(MicropolisTool.AIRPORT));

  private final List<Runnable> subscribers = new CopyOnWriteArrayList<>();
  private final Consumer<@Nullable MicropolisTool> onSelect;
  private @Nullable MicropolisTool current;

  /** The tools as the rows of the palette, from top to bottom. */
  public static List<List<MicropolisTool>> rows() {
    return TOOL_ROWS;
  }

  @Override
  public @Nullable MicropolisTool selected() {
    return current;
  }

  @Override
  public void select(@Nullable MicropolisTool tool) {
    current = tool;
    subscribers.forEach(Runnable::run);
    onSelect.accept(tool);
  }

  /** The price of the chosen tool, empty for none or a free one. */
  public String cost() {
    return costOf(current);
  }

  /** The price of {@code tool}, empty for none or a free one. */
  public static String costOf(@Nullable MicropolisTool tool) {
    int price = tool == null ? 0 : tool.getCost();
    return price == 0 ? "" : GameFormats.funds(price);
  }

  /** Calls {@code subscriber} after every choice; the result ends the subscription. */
  public Runnable subscribe(Runnable subscriber) {
    subscribers.add(subscriber);
    return () -> subscribers.remove(subscriber);
  }
}
