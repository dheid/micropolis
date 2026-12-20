package micropolisj.presentation.client.minimap;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;

/** A main map that records what the small map asks of it. */
public final class FakeViewport implements MiniMapViewport {
  @Getter private final List<String> calls = new ArrayList<>();
  private final List<Runnable> listeners = new ArrayList<>();
  private ViewFrame shown = new ViewFrame(1, 2, 3, 4);

  public void scrollTo(ViewFrame frame) {
    shown = frame;
    listeners.forEach(Runnable::run);
  }

  @Override
  public ViewFrame frame() {
    return shown;
  }

  @Override
  public void centerOn(double tileX, double tileY) {
    calls.add("center " + tileX + " " + tileY);
  }

  @Override
  public void pan(int directionX, int directionY, boolean wholeScreen) {
    calls.add("pan " + directionX + " " + directionY + " " + wholeScreen);
  }

  @Override
  public Runnable subscribe(Runnable changed) {
    listeners.add(changed);
    return () -> listeners.remove(changed);
  }
}
