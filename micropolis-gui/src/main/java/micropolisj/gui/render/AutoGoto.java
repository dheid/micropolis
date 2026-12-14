package micropolisj.gui.render;

import java.awt.Rectangle;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import javax.swing.JViewport;
import lombok.RequiredArgsConstructor;
import micropolisj.engine.Micropolis;
import micropolisj.engine.map.CityLocation;
import org.jspecify.annotations.Nullable;

/** The option "Auto Goto" of the original: the view follows messages to where they happened. */
@RequiredArgsConstructor
public final class AutoGoto {
  private final Supplier<Micropolis> city;
  private final BooleanSupplier drawing;
  private final MicropolisDrawingArea map;
  private final JViewport viewport;

  /**
   * Jumps to the location without an animation, as the motion rule asks. A stroke in progress keeps
   * the view, because scrolling would stretch it to wherever the pointer then is.
   */
  public void follow(@Nullable CityLocation location) {
    if (location == null
        || !city.get().getSettings().getOptions().autoGo()
        || drawing.getAsBoolean()) {
      return;
    }
    Rectangle tile = map.getTileBounds(location.getX(), location.getY());
    ViewCentering.centerOn(viewport, (int) tile.getCenterX(), (int) tile.getCenterY());
  }
}
