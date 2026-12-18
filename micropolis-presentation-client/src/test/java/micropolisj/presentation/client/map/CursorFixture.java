package micropolisj.presentation.client.map;

import java.util.List;
import java.util.function.Consumer;
import lombok.Getter;

/** A keyboard cursor on a map of 120 by 100 tiles, of which a view of 320 by 240 pixels shows. */
@Getter
final class CursorFixture {
  private final MapView view = MapViews.sized(120, 100, 16, 320, 240);
  private final RecordingCursorTools tools = new RecordingCursorTools();
  private final MapCursor cursor = new MapCursor(view, tools);

  CursorFixture(int viewX, int viewY) {
    view.scrollTo(viewX, viewY);
  }

  /** What the cursor asked of the tools while the keys were pressed. */
  static List<String> callsAfter(int viewX, int viewY, Consumer<CursorFixture> keys) {
    CursorFixture fixture = new CursorFixture(viewX, viewY);
    keys.accept(fixture);
    return fixture.getTools().getCalls();
  }
}
