package micropolisj.presentation.views.dialog;

import static micropolisj.subsystem.platform.Snapshot.parts;
import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.Random;
import javax.swing.UIManager;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.newcity.NewCityActions;
import micropolisj.subsystem.platform.Snapshot;
import micropolisj.subsystem.render.OverlayMapView;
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
            CityPanels.generatedMaps(() -> new City(new Random(3)), city -> {}),
            new NewCityActions(() -> {}, () -> {}, () -> {}, () -> {}, () -> {}),
            address -> true);
    OverlayMapView preview = parts(panel, OverlayMapView.class).findFirst().orElseThrow();

    BufferedImage image = Snapshot.picture(preview, preview.getPreferredSize());

    assertThat(new Color(image.getRGB(0, image.getHeight() / 2)))
        .isEqualTo(UIManager.getColor("Component.borderColor"));
  }
}
