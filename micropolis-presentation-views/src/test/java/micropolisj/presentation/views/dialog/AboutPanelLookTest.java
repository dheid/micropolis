package micropolisj.presentation.views.dialog;

import static org.assertj.core.api.Assertions.assertThat;

import javax.swing.JScrollPane;
import micropolisj.subsystem.platform.InterfaceLook;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** The About dialog uses the type hierarchy and fits a small screen. */
class AboutPanelLookTest {

  @AfterEach
  void restore() {
    InterfaceLook.zoom(1);
  }

  @Test
  void showsTheTitleThatItWasGiven() {
    AboutPanelFixture about = new AboutPanelFixture();

    assertThat(about.components()).contains(about.getTitle());
  }

  @Test
  void fitsASmallScreenAtTheLargestZoom() {
    // the most that the look and feel adds on Windows and Linux (175 %)
    InterfaceLook.zoom(1.75f);

    // 1280 x 800 less the title bar
    assertThat(new AboutPanelFixture().getPanel().getPreferredSize())
        .matches(size -> size.width <= 1280 && size.height <= 760, "fits 1280 x 760");
  }

  @Test
  void showsTheWholeInfoTabWithoutScrolling() {
    JScrollPane info =
        new AboutPanelFixture()
            .components()
            .filter(JScrollPane.class::isInstance)
            .map(JScrollPane.class::cast)
            .findFirst()
            .orElseThrow();

    assertThat(info.getViewport().getView().getPreferredSize().height)
        .isLessThanOrEqualTo(info.getPreferredSize().height - info.getInsets().top * 2);
  }
}
