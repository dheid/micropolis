package micropolisj.presentation.views.input;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.util.concurrent.Uninterruptibles;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.swing.SwingUtilities;
import micropolisj.foundation.map.CityLocation;
import org.junit.jupiter.api.Test;

/**
 * The view starts 500 pixels from the upper left corner of the map, so that it shows the tiles 31
 * to 51 across and 31 to 46 down; the tile in its middle is 41, 38.
 */
class MapCursorTest {

  private static final int VIEW_X = 500;
  private static final int VIEW_Y = 500;
  private static final CityLocation MIDDLE = new CityLocation(41, 38);

  // Swing delivers the resize events of the layout on the event thread, so everything happens there
  private static <T> T onTheMap(int viewX, int viewY, Function<CursorFixture, T> work)
      throws ExecutionException {
    FutureTask<T> task = new FutureTask<>(() -> work.apply(new CursorFixture(viewX, viewY)));
    SwingUtilities.invokeLater(task);
    return Uninterruptibles.getUninterruptibly(task);
  }

  private static List<String> callsAfter(Consumer<CursorFixture> keys) throws ExecutionException {
    return callsInViewAt(VIEW_X, VIEW_Y, keys);
  }

  private static List<String> callsInViewAt(int viewX, int viewY, Consumer<CursorFixture> keys)
      throws ExecutionException {
    return onTheMap(
        viewX,
        viewY,
        fixture -> {
          keys.accept(fixture);
          return fixture.getTools().getCalls();
        });
  }

  private static boolean viewShowsAfter(int x, int y, Consumer<CursorFixture> keys)
      throws ExecutionException {
    return onTheMap(
        VIEW_X,
        VIEW_Y,
        fixture -> {
          keys.accept(fixture);
          return fixture.shows(x, y);
        });
  }

  @Test
  void showsTheCursorInTheMiddleOfTheViewAtFirst() throws ExecutionException {
    assertThat(callsAfter(fixture -> fixture.getCursor().move(1, 0))).containsExactly("show 41,38");
  }

  @Test
  void movesByOneTileWithTheArrows() throws ExecutionException {
    assertThat(
            callsAfter(fixture -> {
              fixture.getCursor().placeAt(MIDDLE);
              fixture.getCursor().move(1, -1);
            }))
        .containsExactly("show 42,37");
  }

  @Test
  void movesByAScreenfulWithShift() throws ExecutionException {
    assertThat(
            callsAfter(fixture -> {
              fixture.getCursor().placeAt(MIDDLE);
              fixture.getCursor().moveByScreen(-1, 0);
            }))
        .containsExactly("show 21,38");
  }

  @Test
  void stopsAtTheBorderOfTheMap() throws ExecutionException {
    assertThat(
            callsInViewAt(
                0,
                0,
                fixture -> {
                  fixture.getCursor().placeAt(new CityLocation(0, 0));
                  fixture.getCursor().move(-1, -1);
                }))
        .containsExactly("show 0,0");
  }

  @Test
  void theViewFollowsTheCursor() throws ExecutionException {
    assertThat(
            viewShowsAfter(
                51,
                38,
                fixture -> {
                  fixture.getCursor().placeAt(new CityLocation(50, 38));
                  fixture.getCursor().move(1, 0);
                }))
        .isTrue();
  }
}
