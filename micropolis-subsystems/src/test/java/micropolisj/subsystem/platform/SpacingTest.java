package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Dimension;
import java.awt.Insets;
import javax.swing.border.EmptyBorder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SpacingTest {

  @BeforeEach
  void enlarge() {
    InterfaceLook.zoom(1.5f);
  }

  @AfterEach
  void restore() {
    InterfaceLook.zoom(1);
  }

  @Test
  void distancesGrowWithTheInterface() {
    assertThat(Spacing.length(8)).isEqualTo(12);
  }

  @Test
  void insetsGrowWithTheInterface() {
    assertThat(Spacing.insets(2, 4, 6, 8)).isEqualTo(new Insets(3, 6, 9, 12));
  }

  @Test
  void bordersGrowWithTheInterface() {
    assertThat(((EmptyBorder) Spacing.border(2, 4, 6, 8)).getBorderInsets())
        .isEqualTo(new Insets(3, 6, 9, 12));
  }

  @Test
  void sizesGrowWithTheInterface() {
    assertThat(Spacing.size(80, 20)).isEqualTo(new Dimension(120, 30));
  }
}
