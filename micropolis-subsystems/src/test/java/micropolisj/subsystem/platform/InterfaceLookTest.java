package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.metal.MetalLookAndFeel;
import micropolisj.foundation.setting.InterfaceTheme;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The look of the controls around the map. */
class InterfaceLookTest {

  @BeforeEach
  void startFromSwingsDefault() throws UnsupportedLookAndFeelException {
    UIManager.setLookAndFeel(new MetalLookAndFeel());
    InterfaceLook.install();
  }

  @Test
  void installsTheNeutralLightFlatLaf() {
    assertThat(UIManager.getLookAndFeel()).isInstanceOf(FlatLightLaf.class);
  }

  /** The height of a line of text from ascender to descender, on a 1080p screen at 100 %. */
  private static int bodyHeight() {
    Graphics2D graphics = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB).createGraphics();
    FontMetrics metrics = graphics.getFontMetrics(UIManager.getFont("Label.font"));
    graphics.dispose();
    return metrics.getAscent() + metrics.getDescent();
  }

  @Test
  void textIsLargeEnoughToBeRead() {
    assertThat(bodyHeight()).isGreaterThanOrEqualTo(18);
  }

  @AfterEach
  void restoreTheDefaultTheme() {
    InterfaceLook.apply(InterfaceTheme.LIGHT);
  }

  @Test
  void switchesTheThemeWhileTheGameRuns() {
    InterfaceLook.apply(InterfaceTheme.DARK);

    assertThat(UIManager.getColor("Micropolis.graph.background")).isEqualTo(new Color(0x1e1e1e));
  }

  @Test
  void feedsTheLightFocusColorFromTheSharedColors() {
    assertThat(UIManager.getColor("Component.focusColor")).isEqualTo(new Color(0x00695c));
  }

  @Test
  void feedsTheHighContrastFocusColorFromTheSharedColors() {
    InterfaceLook.apply(InterfaceTheme.HIGH_CONTRAST);

    assertThat(UIManager.getColor("Component.focusColor")).isEqualTo(new Color(0xffd600));
  }

  @Test
  void keepsTheTextSizeWhenTheThemeChanges() {
    InterfaceLook.apply(InterfaceTheme.HIGH_CONTRAST);

    assertThat(UIManager.getFont("Label.font").getSize()).isEqualTo(16);
  }

  @Test
  void leavesScalingToTheInterfaceSizeSetting() {
    assertThat(System.getProperty("flatlaf.uiScale.enabled")).isEqualTo("false");
  }
}
