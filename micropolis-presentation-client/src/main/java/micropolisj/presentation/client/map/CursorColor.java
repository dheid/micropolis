package micropolisj.presentation.client.map;

import static com.google.common.base.Preconditions.checkArgument;

import com.google.common.base.Splitter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads the colors of the tool cursors from their strings: {@code #rrggbb} or {@code rgba(…)}. */
final class CursorColor {
  private static final Pattern HEX = Pattern.compile("#\\p{XDigit}{6}");
  private static final Pattern RGBA = Pattern.compile("rgba\\((.*)\\)");
  private static final int OPAQUE = 0xFF00_0000;
  private static final int MAX_ALPHA = 255;
  private static final double ALPHA_SCALE = 256.0;

  private CursorColor() {}

  /** The color as ARGB. */
  static int parse(String text) {
    if (HEX.matcher(text).matches()) {
      return OPAQUE | Integer.parseInt(text.substring(1), 16);
    }
    Matcher rgba = RGBA.matcher(text);
    checkArgument(rgba.matches(), "invalid color format: %s", text);
    List<String> parts = Splitter.on(',').trimResults().splitToList(rgba.group(1));
    checkArgument(parts.size() == 4, "invalid color format: %s", text);
    int alpha =
        Math.min(MAX_ALPHA, (int) Math.floor(Double.parseDouble(parts.get(3)) * ALPHA_SCALE));
    return alpha << 24
        | Integer.parseInt(parts.get(0)) << 16
        | Integer.parseInt(parts.get(1)) << 8
        | Integer.parseInt(parts.get(2));
  }
}
