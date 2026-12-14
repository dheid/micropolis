package micropolisj.gui.dialog;

import static micropolisj.gui.platform.Snapshot.parts;
import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.Random;
import javax.swing.UIManager;
import micropolisj.engine.Micropolis;
import micropolisj.gui.platform.Snapshot;
import micropolisj.gui.render.OverlayMapView;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.Test;

/** The preview of a new city has a hairline frame instead of a bevel. */
class NewCityFrameTest {

  @Test
  void framesTheMapPreview() {
    NewCityPanel panel =
        new NewCityPanel(
            /* showCancelOption= */ false,
            0,
            CityPanels.generatedMaps(() -> new Micropolis(new Random(3)), city -> {}),
            new NewCityActions(() -> {}, () -> {}, () -> {}, () -> {}));
    OverlayMapView preview = parts(panel, OverlayMapView.class).findFirst().orElseThrow();

    BufferedImage image = Snapshot.picture(preview, preview.getPreferredSize());

    assertThat(new Color(image.getRGB(0, image.getHeight() / 2)))
        .isEqualTo(UIManager.getColor("Component.borderColor"));
  }
}
