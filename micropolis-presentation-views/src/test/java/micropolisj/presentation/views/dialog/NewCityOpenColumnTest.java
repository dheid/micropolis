package micropolisj.presentation.views.dialog;

import static micropolisj.presentation.views.dialog.NewCityPanelTest.find;
import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Rectangle;
import javax.swing.JButton;
import javax.swing.JLabel;
import micropolisj.presentation.client.text.GuiStrings;
import org.junit.jupiter.api.Test;

/** The right column of the {@link NewCityPanel} and the headings of the tasks. */
class NewCityOpenColumnTest {

  private static String text(String key) {
    return GuiStrings.STRINGS.getString(key);
  }

  @Test
  void namesEveryTaskWithAHeading() {
    LaidOutNewCity city = new LaidOutNewCity(/* showCancelOption= */ false);

    assertThat(find(city.getPanel(), JLabel.class))
        .extracting(JLabel::getText)
        .contains(text("welcome.new_city"), text("menu.difficulty"), text("welcome.open_city"));
  }

  @Test
  void theFirstStartHasNoQuitButton() {
    LaidOutNewCity city = new LaidOutNewCity(/* showCancelOption= */ false);

    assertThat(find(city.getPanel(), JButton.class))
        .extracting(JButton::getText)
        .containsExactlyInAnyOrder(
            "‹",
            "›",
            text("welcome.play_this_map"),
            text("welcome.load_city"),
            text("welcome.samples"),
            text("welcome.scenarios"),
            text("welcome.manual") + " ↗",
            text("menu.options.settings"));
  }

  @Test
  void openedFromTheGameCancelIsAtTheBottomRight() {
    LaidOutNewCity city = new LaidOutNewCity(/* showCancelOption= */ true);
    Rectangle cancel = city.button("welcome.cancel");

    assertThat(find(city.getPanel(), JButton.class))
        .allSatisfy(b ->
            assertThat(
                    new int[] {
                      cancel.y - city.bounds(b).y,
                      cancel.x + cancel.width - city.bounds(b).x - city.bounds(b).width
                    })
                .satisfies(d -> assertThat(Math.min(d[0], d[1])).isNotNegative()));
  }

  @Test
  void theWaysToOpenACityAreListedRightOfThePreview() {
    LaidOutNewCity city = new LaidOutNewCity(/* showCancelOption= */ true);
    Rectangle preview = city.preview();

    assertThat(city.button("welcome.load_city").x).isGreaterThan(preview.x + preview.width);
  }

  @Test
  void theWaysToOpenACityAreEquallyWide() {
    LaidOutNewCity city = new LaidOutNewCity(/* showCancelOption= */ true);
    int width = city.button("welcome.load_city").width;

    assertThat(
            new int[] {
              city.button("welcome.samples").width, city.button("welcome.scenarios").width
            })
        .containsOnly(width);
  }
}
