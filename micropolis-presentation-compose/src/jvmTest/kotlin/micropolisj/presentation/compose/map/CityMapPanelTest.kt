package micropolisj.presentation.compose.map

import java.awt.Dimension
import java.util.Random
import javax.swing.SwingUtilities
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class CityMapPanelTest {
  @Test
  fun asksForTheWholeMapSoThatTheWindowCanBePacked() {
    var preferred: Dimension? = null
    SwingUtilities.invokeAndWait {
      val map =
        CityMapPanel(
          City(Random(1)).mapSource,
          TILE,
          StoppedTimer,
          InterfaceTheme.entries.first(),
          1f,
        )
      preferred = map.panel.preferredSize
    }

    assertThat(preferred).isEqualTo(Dimension(120 * TILE, 100 * TILE))
  }
}
