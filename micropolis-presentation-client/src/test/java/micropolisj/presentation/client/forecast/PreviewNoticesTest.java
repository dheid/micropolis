package micropolisj.presentation.client.forecast;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static org.assertj.core.api.Assertions.assertThat;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** What the player is told, so that a click that builds nothing explains itself. */
class PreviewNoticesTest {
  private final PreviewedTown town = new PreviewedTown();
  private final List<String> shown = new ArrayList<>();

  @BeforeEach
  void follow() {
    PreviewNotices.follow(town.getPreviews(), shown::add);
    town.previewsAPoliceStation();
  }

  private static String text(String key) {
    return MessageFormat.format(
        STRINGS.getString(key),
        STRINGS.getString("tool.POLICE.name"),
        STRINGS.getString("menu.options.tool_preview"));
  }

  @Test
  void sayThatNothingIsBuiltAndHowToChangeThat() {
    assertThat(shown).containsExactly(text("preview.started"));
  }

  @Test
  void sayThatTheForecastIsReady() {
    town.getForecaster().finish();

    assertThat(shown).endsWith(text("preview.finished"));
  }

  @Test
  void sayThatTheForecastFailed() {
    town.getForecaster().breakDown();

    assertThat(shown).endsWith(text("preview.failed"));
  }

  @Test
  void sayNothingWhenThePreviewIsClosed() {
    town.getPreviews().dismiss();

    assertThat(shown).hasSize(1);
  }
}
