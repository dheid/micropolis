package micropolisj.presentation.client.tool;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Predicate;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CityOptions;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.Tuning;
import micropolisj.gameplay.tool.MicropolisTool;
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
          List.of(
              MicropolisTool.WIDE_ROADS, MicropolisTool.TRAIN_STATION, MicropolisTool.CITY_HALL),
          List.of(MicropolisTool.CHALK, MicropolisTool.ERASER),
          List.of(MicropolisTool.RESIDENTIAL, MicropolisTool.COMMERCIAL, MicropolisTool.INDUSTRIAL),
          List.of(MicropolisTool.FIRE, MicropolisTool.QUERY, MicropolisTool.POLICE),
          List.of(MicropolisTool.POWERPLANT, MicropolisTool.NUCLEAR),
          List.of(MicropolisTool.WIND, MicropolisTool.SOLAR),
          List.of(MicropolisTool.STADIUM, MicropolisTool.SEAPORT),
          List.of(MicropolisTool.AIRPORT),
          List.of(MicropolisTool.MUSEUM, MicropolisTool.STAGE, MicropolisTool.LARGE_PARK),
          List.of(MicropolisTool.LANDMARK));

  private final List<Runnable> subscribers = new CopyOnWriteArrayList<>();
  private final Consumer<@Nullable MicropolisTool> onSelect;
  private Predicate<CityRule> rules = rule -> false;

  /** The values that hold the prices. */
  @Getter private Tuning tuning = Tuning.DEFAULT;

  private @Nullable MicropolisTool current;

  /** Takes the rules and the prices of a city. */
  public void offer(CityOptions options) {
    tuning = options.tuningInForce();
    offer(options::has);
  }

  /** Takes the rules of the modern mode that are on; the tools of a rule that is off leave. */
  public void offer(Predicate<CityRule> hasRule) {
    rules = hasRule;
    if (current != null && !offers(current)) {
      select(current);
    } else {
      subscribers.forEach(Runnable::run);
    }
  }

  /** Whether the tool can be chosen, with the rules that are on. */
  @Override
  public boolean offers(MicropolisTool tool) {
    return tool.getRule().map(rules::test).orElse(true);
  }

  /** The rows of the palette with the tools that are offered. */
  public List<List<MicropolisTool>> offeredRows() {
    return TOOL_ROWS.stream()
        .map(row -> row.stream().filter(this::offers).toList())
        .filter(row -> !row.isEmpty())
        .toList();
  }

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
    // the query tool builds nothing, so a tool that is not offered turns into no misplaced building
    current = tool == null || offers(tool) ? tool : MicropolisTool.QUERY;
    subscribers.forEach(Runnable::run);
    onSelect.accept(current);
  }

  /** The price of the chosen tool, empty for none or a free one. */
  public String cost() {
    return ToolPrice.textOf(current, tuning);
  }

  /** Calls {@code subscriber} after every choice; the result ends the subscription. */
  public Runnable subscribe(Runnable subscriber) {
    subscribers.add(subscriber);
    return () -> subscribers.remove(subscriber);
  }
}
