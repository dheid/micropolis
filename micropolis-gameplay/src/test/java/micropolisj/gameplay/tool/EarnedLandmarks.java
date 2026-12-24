package micropolisj.gameplay.tool;

import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.statistics.ChronicleEvent;

/** A flat city of the modern mode that has reached some city classes. */
@Getter
final class EarnedLandmarks {

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  EarnedLandmarks(ChronicleEvent... reached) {
    parts.getSettings().setMode(GameMode.MODERN);
    reach(reached);
  }

  void reach(ChronicleEvent... classes) {
    for (ChronicleEvent reached : classes) {
      parts.getHistory().getChronicle().enter(reached, 100);
    }
  }

  ToolResult place(int x, int y) {
    return TownFixture.build(city, MicropolisTool.LANDMARK, x, y);
  }

  ToolPreview preview(int x, int y) {
    return MicropolisTool.LANDMARK.beginStroke(city.getToolTarget(), x, y).getPreview();
  }

  char tileAt(int x, int y) {
    return city.getCityMap().getTile(x, y);
  }
}
