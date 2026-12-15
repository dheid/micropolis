package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import javax.swing.UIManager;
import micropolisj.foundation.setting.InterfaceTheme;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The part of the interface size the look and feel adds to Java2D. */
class InterfaceZoomTest {

  @BeforeEach
  void installTheLook() {
    InterfaceLook.install();
  }

  @AfterEach
  void restore() {
    InterfaceLook.zoom(1);
    InterfaceLook.apply(InterfaceTheme.LIGHT);
  }

  private static int textSize() {
    return UIManager.getFont("Label.font").getSize();
  }

  @Test
  void enlargesTextAndControlsByTheZoom() {
    InterfaceLook.zoom(1.5f);

    assertThat(textSize()).isEqualTo(24);
  }

  @Test
  void keepsTheZoomWhenTheThemeChanges() {
    InterfaceLook.zoom(1.25f);

    InterfaceLook.apply(InterfaceTheme.DARK);

    assertThat(textSize()).isEqualTo(20);
  }
}
