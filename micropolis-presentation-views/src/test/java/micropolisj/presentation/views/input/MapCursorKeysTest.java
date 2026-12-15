package micropolisj.presentation.views.input;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.util.concurrent.Uninterruptibles;
import java.awt.event.ActionEvent;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import micropolisj.foundation.map.CityLocation;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The cursor starts on the tile 41, 38 in the middle of a view of 20 by 15 tiles. */
class MapCursorKeysTest {

  // Swing delivers the resize events of the layout on the event thread, so everything happens there
  private static List<String> callsAfter(String keys) throws ExecutionException {
    FutureTask<List<String>> task = new FutureTask<>(() -> press(keys));
    SwingUtilities.invokeLater(task);
    return Uninterruptibles.getUninterruptibly(task);
  }

  private static List<String> press(String keys) {
    CursorFixture fixture = new CursorFixture(500, 500);
    fixture.getCursor().placeAt(new CityLocation(41, 38));
    ContentShortcuts.bindCursor(fixture.getMap(), fixture.getCursor());
    Object name =
        fixture.getMap().getInputMap(JComponent.WHEN_FOCUSED).get(KeyStroke.getKeyStroke(keys));
    Action action = fixture.getMap().getActionMap().get(name);
    action.actionPerformed(new ActionEvent(fixture.getMap(), 0, keys));
    return fixture.getTools().getCalls();
  }

  @ParameterizedTest
  @CsvSource({
    "LEFT, 40, 38",
    "RIGHT, 42, 38",
    "UP, 41, 37",
    "DOWN, 41, 39",
    "KP_LEFT, 40, 38",
    "KP_DOWN, 41, 39"
  })
  void movesByOneTileWithTheArrows(String keys, int x, int y) throws ExecutionException {
    assertThat(callsAfter(keys)).containsExactly("show " + x + "," + y);
  }

  @ParameterizedTest
  @CsvSource({
    "shift LEFT, 21, 38",
    "shift RIGHT, 61, 38",
    "shift UP, 41, 23",
    "shift DOWN, 41, 53"
  })
  void movesByAScreenfulWithShiftAndTheArrows(String keys, int x, int y) throws ExecutionException {
    assertThat(callsAfter(keys)).containsExactly("show " + x + "," + y);
  }
}
