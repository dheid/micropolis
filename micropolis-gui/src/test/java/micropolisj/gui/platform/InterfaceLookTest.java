package micropolisj.gui.platform;

import static org.assertj.core.api.Assertions.assertThat;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.metal.MetalLookAndFeel;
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

  @Test
  void keepsTheTextSizeOfSwingsDefault() {
    assertThat(UIManager.getFont("Label.font").getSize()).isEqualTo(12);
  }

  @Test
  void leavesScalingToTheInterfaceSizeSetting() {
    assertThat(System.getProperty("flatlaf.uiScale.enabled")).isEqualTo("false");
  }
}
