package micropolisj.presentation.client.forecast;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.text.MessageFormat;
import java.util.function.Consumer;

/**
 * Tells the player what became of a click that built nothing, and which switch makes it build
 * again, so that nobody has to guess, in a lesson of the tutorial neither.
 */
public final class PreviewNotices {
  private PreviewNotices() {}

  /** Passes a line to {@code shown} whenever a forecast starts or ends. */
  public static void follow(PreviewMode previews, Consumer<String> shown) {
    previews.subscribe(() -> {
      switch (previews.getState()) {
        case NoPreview() -> {
          // the player or the city ended it, which explains itself
        }
        case RunningPreview started -> shown.accept(text("started", started.placement()));
        case FinishedPreview finished -> shown.accept(text("finished", finished.placement()));
        case FailedPreview failed -> shown.accept(text("failed", failed.placement()));
      }
    });
  }

  private static String text(String event, Placement placement) {
    return MessageFormat.format(
        STRINGS.getString("preview." + event),
        STRINGS.getString("tool." + placement.tool().name() + ".name"),
        STRINGS.getString("menu.options.tool_preview"));
  }
}
