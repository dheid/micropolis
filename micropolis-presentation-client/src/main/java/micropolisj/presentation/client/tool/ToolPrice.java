package micropolisj.presentation.client.tool;

import micropolisj.gameplay.setting.Tuning;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.text.GameFormats;
import org.jspecify.annotations.Nullable;

/** The price of a tool as the palette and the pie menu show it. */
public final class ToolPrice {
  private ToolPrice() {}

  /** The price of {@code tool} in a city with these values, empty for none or a free one. */
  public static String textOf(@Nullable MicropolisTool tool, Tuning tuning) {
    int price = tool == null ? 0 : tool.costIn(tuning);
    return price == 0 ? "" : GameFormats.funds(price);
  }
}
