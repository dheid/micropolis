package micropolisj.presentation.client.forecast;

import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolStroke;
import micropolisj.gameplay.tool.ToolTarget;

/**
 * What a stroke of the player would place, without the city it was drawn in, so that it can be
 * tried in a copy.
 *
 * @param startX the column where the stroke began
 * @param startY the row where the stroke began
 * @param endX the column it was dragged to, the first one for a single click
 * @param endY the row it was dragged to, the first one for a single click
 * @param straight whether the player asked for a straight line
 */
public record Placement(
    MicropolisTool tool, int startX, int startY, int endX, int endY, boolean straight) {

  static Placement from(ToolStroke stroke) {
    return new Placement(
        stroke.getTool(),
        stroke.getXpos(),
        stroke.getYpos(),
        stroke.getXdest(),
        stroke.getYdest(),
        stroke.isStraight());
  }

  /** The ground it would cover. */
  public CityRect area() {
    // a building is placed around its tile, one tile up and left of it
    int size = tool.getSize();
    int margin = size > 1 ? 1 : 0;
    return new CityRect(
        Math.min(startX, endX) - margin,
        Math.min(startY, endY) - margin,
        (Math.abs(endX - startX) / size + 1) * size,
        (Math.abs(endY - startY) / size + 1) * size);
  }

  CityLocation start() {
    return new CityLocation(startX, startY);
  }

  /** The same stroke in another city. */
  ToolStroke strokeOn(ToolTarget target) {
    ToolStroke stroke = tool.beginStroke(target, startX, startY);
    stroke.dragTo(endX, endY);
    stroke.setStraight(straight);
    return stroke;
  }
}
