package micropolisj.gui;

import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.engine.Micropolis;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.event.Sound;
import micropolisj.engine.map.CityLocation;
import micropolisj.engine.tool.MicropolisTool;
import micropolisj.engine.tool.ToolStroke;

/** Uses a tool on the city and tells the player what came of it. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class ToolOutcome {
  private final Supplier<Micropolis> city;
  private final ToolFeedback effects;

  void query(CityLocation location) {
    if (city.get().getCityMap().testBounds(location.getX(), location.getY())) {
      effects.queried(location.getX(), location.getY());
    }
  }

  void apply(ToolStroke stroke) {
    if (stroke.demolishesLargeBuilding() && !effects.confirmDemolition()) {
      return;
    }
    CityLocation location = stroke.getLocation();
    switch (stroke.apply()) {
      case SUCCESS -> {
        effects.sound(
            stroke.getTool() == MicropolisTool.BULLDOZER ? Sound.BULLDOZE : Sound.BUILD, location);
        effects.built();
      }
      case UH_OH -> {
        effects.message(MicropolisMessage.BULLDOZE_FIRST);
        effects.sound(Sound.UHUH, location);
      }
      case INSUFFICIENT_FUNDS -> {
        effects.message(MicropolisMessage.INSUFFICIENT_FUNDS);
        effects.sound(Sound.SORRY, location);
      }
      case NONE -> {}
    }
  }
}
