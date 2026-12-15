package micropolisj.presentation.views.input;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import micropolisj.presentation.client.tool.CursorTools;

/** Writes down what the keyboard asks of the tools, and pretends to draw when told to. */
@Getter
final class RecordingCursorTools implements CursorTools {

  private final List<String> calls = new ArrayList<>();

  @Setter private boolean drawing;

  @Override
  public void showAt(int x, int y) {
    calls.add("show " + x + "," + y);
  }

  @Override
  public void beginAt(int x, int y) {
    calls.add("begin " + x + "," + y);
  }

  @Override
  public void drawTo(int x, int y) {
    calls.add("draw " + x + "," + y);
  }

  @Override
  public void finishDrawing() {
    calls.add("finish");
  }
}
