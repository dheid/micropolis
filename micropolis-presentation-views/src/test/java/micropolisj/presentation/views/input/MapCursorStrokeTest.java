package micropolisj.presentation.views.input;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.util.concurrent.Uninterruptibles;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;
import micropolisj.foundation.map.CityLocation;
import org.junit.jupiter.api.Test;

/** The cursor stands on the tile 41, 38 in the middle of the view, where the keys use the tool. */
class MapCursorStrokeTest {

  private static final CityLocation MIDDLE = new CityLocation(41, 38);

  // Swing delivers the resize events of the layout on the event thread, so everything happens there
  private static List<String> callsAfter(Consumer<CursorFixture> keys) throws ExecutionException {
    FutureTask<List<String>> task =
        new FutureTask<>(() -> {
          CursorFixture fixture = new CursorFixture(500, 500);
          keys.accept(fixture);
          return fixture.getTools().getCalls();
        });
    SwingUtilities.invokeLater(task);
    return Uninterruptibles.getUninterruptibly(task);
  }

  @Test
  void beginsTheStrokeAtTheCursor() throws ExecutionException {
    assertThat(
            callsAfter(fixture -> {
              fixture.getCursor().placeAt(MIDDLE);
              fixture.getCursor().apply();
            }))
        .containsExactly("begin 41,38");
  }

  @Test
  void appliesTheStrokeWithTheSecondPress() throws ExecutionException {
    assertThat(
            callsAfter(fixture -> {
              fixture.getCursor().placeAt(MIDDLE);
              fixture.getTools().setDrawing(true);
              fixture.getCursor().apply();
            }))
        .containsExactly("finish");
  }

  @Test
  void drawsTheStrokeOnWithTheArrows() throws ExecutionException {
    assertThat(
            callsAfter(fixture -> {
              fixture.getCursor().placeAt(MIDDLE);
              fixture.getTools().setDrawing(true);
              fixture.getCursor().move(0, 1);
            }))
        .containsExactly("draw 41,39");
  }

  @Test
  void theFirstPressOnlyShowsTheCursor() throws ExecutionException {
    assertThat(callsAfter(fixture -> fixture.getCursor().apply())).containsExactly("show 41,38");
  }

  @Test
  void showsTheCursorWhereItStandsWhenTheToolChanges() throws ExecutionException {
    assertThat(
            callsAfter(fixture -> {
              fixture.getCursor().placeAt(new CityLocation(45, 40));
              fixture.getCursor().show();
            }))
        .containsExactly("show 45,40");
  }
}
