package micropolisj.presentation.client.map;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.presentation.client.chalk.ChalkBoard;
import micropolisj.presentation.client.chalk.ChalkPen;
import micropolisj.presentation.client.tool.PointerTools;

/** Writes down what the keys and the mouse ask of the tools, and pretends to draw when told to. */
@Getter
final class RecordingCursorTools implements PointerTools {

  private final List<String> calls = new ArrayList<>();

  @Setter private boolean drawing;

  private final ChalkBoard chalk = new ChalkBoard();
  private final ChalkPen pen = new ChalkPen(chalk);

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

  @Override
  public void query(CityLocation at) {
    calls.add("query " + at.getX() + "," + at.getY());
  }

  @Override
  public void queryNext(CityLocation at) {
    calls.add("query next " + at.getX() + "," + at.getY());
  }

  @Override
  public void setStraightLine(boolean straightLine) {
    if (straightLine) {
      calls.add("straight");
    }
  }

  @Override
  public void setBulldozing(boolean bulldozing) {
    if (bulldozing) {
      calls.add("bulldoze");
    }
  }
}
