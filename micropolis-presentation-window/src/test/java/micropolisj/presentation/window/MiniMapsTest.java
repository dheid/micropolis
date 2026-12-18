package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.InvocationTargetException;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import micropolisj.gameplay.City;
import micropolisj.presentation.compose.minimap.MiniMapPanel;
import micropolisj.presentation.views.setting.InMemorySettings;
import micropolisj.testing.CityMaps;
import org.junit.jupiter.api.Test;

class MiniMapsTest {
  @Test
  void showsTheCityThatIsPlayed() throws InvocationTargetException, InterruptedException {
    City city = new City(new Random(1));
    AtomicReference<MiniMapPanel> panel = new AtomicReference<>();

    SwingUtilities.invokeAndWait(() ->
        panel.set(
            MiniMaps.forMap(
                city.getMapSource(),
                CityMaps.drawingArea(city),
                new JScrollPane(),
                InMemorySettings.create())));

    assertThat(panel.get().getModel().getCity()).isSameAs(city.getMapSource());
  }
}
