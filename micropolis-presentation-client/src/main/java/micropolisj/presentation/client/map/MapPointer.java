package micropolisj.presentation.client.map;

import java.util.Set;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.presentation.client.pie.PieMenu;
import micropolisj.presentation.client.tool.PointerTools;
import org.jspecify.annotations.Nullable;

/**
 * Hands what the mouse does on the map to the panning and to the tools: the primary button uses the
 * selected tool, the secondary one opens the pie menu or, where that is switched off, asks what is
 * at a tile, an open pie menu takes all the buttons, and the keyboard cursor carries on where the
 * mouse last acted. A front end may report a pointer that only rests again, for example after it
 * laid out its window anew; such a report leaves the cursor where the keys put it.
 */
@RequiredArgsConstructor
public final class MapPointer {
  private final MapView view;
  private final PointerTools tools;
  private final MapCursor cursor;
  private final DragPan pan;
  private final Runnable hideCursor;
  private final PieMenu pie;
  private @Nullable PointerAt lastSeen;

  /** A button was pressed; where the view shows no map, nothing happens. */
  public void press(PointerButton button, PointerAt at) {
    lastSeen = at;
    if (pressPie(button, at) || !onMap(at) || pan.press(button, at.x(), at.y())) {
      return;
    }
    CityLocation tile = follow(at);
    if (button == PointerButton.SECONDARY) {
      tools.query(tile);
    } else if (button == PointerButton.PRIMARY && !at.shift() && tools.getPen().isInHand()) {
      tools.getPen().down(view.chalkPointAt(at.x(), at.y()));
      tools.showAt(tile.getX(), tile.getY());
    } else if (button == PointerButton.PRIMARY) {
      tools.setStraightLine(at.control());
      tools.setBulldozing(at.shift());
      tools.beginAt(tile.getX(), tile.getY());
    }
  }

  /** The pointer moved while the buttons are held. */
  public void drag(Set<PointerButton> held, PointerAt at) {
    lastSeen = at;
    if (pie.view().isPresent()) {
      pie.move(at.x(), at.y());
      return;
    }
    if (pan.drag(at.x(), at.y())) {
      return;
    }
    CityLocation tile = follow(at);
    if (held.contains(PointerButton.SECONDARY)) {
      tools.queryNext(tile);
    }
    if (held.contains(PointerButton.PRIMARY) && tools.getPen().isDown()) {
      tools.getPen().moveTo(view.chalkPointAt(at.x(), at.y()));
      tools.showAt(tile.getX(), tile.getY());
    } else if (held.contains(PointerButton.PRIMARY)) {
      tools.setStraightLine(at.control());
      tools.drawTo(tile.getX(), tile.getY());
    }
  }

  /** A button was released; a query neither ends the stroke nor moves the cursor of the tool. */
  public void release(PointerButton button, PointerAt at) {
    lastSeen = at;
    if (pie.view().isPresent()) {
      pie.release(at.x(), at.y());
      return;
    }
    if (pan.release(button) || button == PointerButton.SECONDARY) {
      return;
    }
    tools.setStraightLine(at.control());
    tools.finishDrawing();
  }

  /** Shows where the tool would be used, or no cursor where the view shows no map. */
  public void move(PointerAt at) {
    boolean rests = lastSeen != null && lastSeen.x() == at.x() && lastSeen.y() == at.y();
    lastSeen = at;
    if (pie.view().isPresent()) {
      pie.move(at.x(), at.y());
      return;
    }
    if (rests && cursor.isMovedByKeys()) {
      return;
    }
    if (!onMap(at)) {
      hideCursor.run();
      return;
    }
    CityLocation tile = follow(at);
    tools.showAt(tile.getX(), tile.getY());
  }

  /** The pointer left the map, so the cursor of the tool goes. */
  public void exit() {
    hideCursor.run();
  }

  // the middle button closes an open menu and drags the map as always
  private boolean pressPie(PointerButton button, PointerAt at) {
    if (button == PointerButton.MIDDLE) {
      pie.cancel();
      return false;
    }
    boolean opens = button == PointerButton.SECONDARY && pie.isEnabled() && onMap(at);
    if (pie.view().isEmpty() && !opens) {
      return false;
    }
    pie.press(at.x(), at.y());
    return true;
  }

  // a map smaller than the view leaves space right of it and below it
  private boolean onMap(PointerAt at) {
    CityLocation tile = view.tileAt(at.x(), at.y());
    return tile.getX() >= 0
        && tile.getY() >= 0
        && tile.getX() < view.getColumns()
        && tile.getY() < view.getRows();
  }

  // the keys carry on where the mouse last acted
  private CityLocation follow(PointerAt at) {
    CityLocation tile = view.tileAt(at.x(), at.y());
    cursor.placeAt(tile);
    return tile;
  }
}
