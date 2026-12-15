package micropolisj.presentation.views.panel;

import static micropolisj.subsystem.platform.Snapshot.parts;
import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Font;
import java.util.Random;
import javax.swing.JLabel;
import javax.swing.UIManager;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Headings take their font from the type hierarchy of the look and feel. */
class HeadingStylesTest {

  @ParameterizedTest
  @ValueSource(strings = {"public-opinion", "statistics-head"})
  void evaluationHeadingsAreThirdLevelHeadings(String key) {
    String text = GuiStrings.STRINGS.getString(key);

    Font font =
        parts(CityPanels.evaluationPane(new City(new Random(3))), JLabel.class)
            .filter(label -> text.equals(label.getAccessibleContext().getAccessibleName()))
            .findFirst()
            .orElseThrow()
            .getFont();

    assertThat(font).isEqualTo(UIManager.getFont("h3.font"));
  }
}
