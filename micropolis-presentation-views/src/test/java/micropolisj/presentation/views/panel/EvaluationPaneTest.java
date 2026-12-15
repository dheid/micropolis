package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.Container;
import java.awt.Rectangle;
import java.util.Locale;
import java.util.Random;
import javax.swing.AbstractButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.subsystem.platform.Snapshot;
import micropolisj.subsystem.platform.Spacing;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** The public opinion and the statistics, as a table in the side panel. */
class EvaluationPaneTest {

  private final EvaluationPane pane = CityPanels.evaluationPane(new City(new Random(1)));

  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  private static void layOut(Component component) {
    component.doLayout();
    if (component instanceof Container container) {
      for (Component child : container.getComponents()) {
        layOut(child);
      }
    }
  }

  private int rightEdgeOf(String text) {
    JLabel label =
        Snapshot.parts(pane, JLabel.class)
            .filter(each -> text.equals(each.getText()))
            .findFirst()
            .orElseThrow();
    Rectangle bounds = SwingUtilities.convertRectangle(label.getParent(), label.getBounds(), pane);
    return bounds.x + bounds.width;
  }

  @AfterEach
  void backToEnglish() {
    Locale.setDefault(Locale.ENGLISH);
  }

  @ParameterizedTest
  @ValueSource(strings = {"en", "bn", "de", "es", "fr", "hi", "ja", "pt-BR", "sv", "zh-CN"})
  void fitsIntoTheNarrowSidePanel(String language) {
    Locale.setDefault(Locale.forLanguageTag(language));
    EvaluationPane translated = CityPanels.evaluationPane(new City(new Random(1)));

    assertThat(translated.getPreferredSize().width).isLessThanOrEqualTo(Spacing.length(240));
  }

  @Test
  void alignsTheValuesOfOpinionAndStatistics() {
    pane.setSize(pane.getPreferredSize());
    layOut(pane);

    // the share of yes votes and the assessed value of the city
    assertThat(rightEdgeOf("0%")).isEqualTo(rightEdgeOf(GameFormats.funds(0)));
  }

  @Test
  void hasNoButtonToCloseIt() {
    assertThat(Snapshot.parts(pane, AbstractButton.class)).isEmpty();
  }
}
