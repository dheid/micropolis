package micropolisj.presentation.window;

import java.util.Optional;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.PlacementProblem;
import micropolisj.gameplay.tool.ToolPreview;
import micropolisj.gameplay.tool.ToolStroke;

/** Uses a tool on the city and tells the player what came of it. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class ToolOutcome {
  private final Supplier<CityMap> map;
  private final ToolFeedback effects;

  void query(CityLocation location) {
    if (map.get().testBounds(location.getX(), location.getY())) {
      effects.queried(location.getX(), location.getY());
    }
  }

  void apply(ToolStroke stroke) {
    if (stroke.demolishesLargeBuilding() && !effects.confirmDemolition()) {
      return;
    }
    CityLocation location = stroke.getLocation();
    ToolPreview plan = stroke.getPreview();
    switch (stroke.apply()) {
      case SUCCESS -> {
        effects.sound(
            stroke.getTool() == MicropolisTool.BULLDOZER ? Sound.BULLDOZE : Sound.BUILD, location);
        effects.built();
      }
      // a tool that reaches beyond the city finds nothing in the way, yet cannot build
      case UH_OH -> refuse(plan.getProblem(), location);
      case INSUFFICIENT_FUNDS -> {
        effects.message(MicropolisMessage.INSUFFICIENT_FUNDS);
        effects.sound(Sound.SORRY, location);
      }
      case NONE -> {
        if (plan.getProblem().isPresent()) {
          refuse(plan.getProblem(), location);
        }
      }
    }
  }

  private void refuse(Optional<PlacementProblem> problem, CityLocation location) {
    effects.message(
        problem.map(ToolOutcome::explanation).orElse(MicropolisMessage.BEYOND_CITY_EDGE));
    effects.sound(Sound.UHUH, location);
  }

  private static MicropolisMessage explanation(PlacementProblem problem) {
    return switch (problem) {
      case WATER -> MicropolisMessage.CANNOT_BUILD_ON_WATER;
      case BUILDING -> MicropolisMessage.BUILDING_IN_THE_WAY;
      case OBSTACLE -> MicropolisMessage.BULLDOZE_FIRST;
      case RUBBLE -> MicropolisMessage.RUBBLE_IN_THE_WAY;
      case TREES -> MicropolisMessage.TREES_IN_THE_WAY;
    };
  }
}
