package micropolisj.presentation.views.dialog;

import static micropolisj.presentation.views.dialog.NewCityPanelTest.find;
import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Rectangle;
import javax.swing.JRadioButton;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;
import org.junit.jupiter.api.Test;

/** The left column of the {@link NewCityPanel}: founding a city. */
class NewCityLayoutTest {
  private final LaidOutNewCity city = new LaidOutNewCity(/* showCancelOption= */ true);

  private Rectangle firstDifficulty() {
    return city.bounds(find(city.getPanel(), JRadioButton.class).get(0));
  }

  @Test
  void thePreviousArrowIsLeftOfThePreview() {
    Rectangle previous = city.arrow("welcome.previous_map");

    assertThat(previous.x + previous.width).isLessThanOrEqualTo(city.preview().x);
  }

  @Test
  void theNextArrowIsRightOfThePreview() {
    Rectangle preview = city.preview();

    assertThat(city.arrow("welcome.next_map").x).isGreaterThanOrEqualTo(preview.x + preview.width);
  }

  @Test
  void theDifficultiesSitSideBySide() {
    int row = firstDifficulty().y;

    assertThat(find(city.getPanel(), JRadioButton.class))
        .extracting(b -> city.bounds(b).y)
        .containsOnly(row);
  }

  @Test
  void aLineSeparatesFoundingFromOpening() {
    assertThat(find(city.getPanel(), JSeparator.class))
        .extracting(JSeparator::getOrientation)
        .containsExactly(SwingConstants.VERTICAL);
  }

  @Test
  void theFoundButtonIsBelowTheDifficulties() {
    Rectangle level = firstDifficulty();

    assertThat(city.button("welcome.play_this_map").y)
        .isGreaterThanOrEqualTo(level.y + level.height);
  }
}
