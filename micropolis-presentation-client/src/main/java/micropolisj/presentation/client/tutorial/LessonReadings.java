package micropolisj.presentation.client.tutorial;

import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.gameplay.tool.MicropolisTool;

/**
 * What the condition of a step reads: the city as it is now, and what the player did since the
 * lesson began. Conditions about buildings, roads and power read the tiles, because they change
 * with the tool action, also while the game is paused; the population only changes when it runs.
 */
public interface LessonReadings {

  TileView tiles();

  /** The centers of the powered zones without a road, a rail or a served station beside them. */
  List<CityLocation> zonesWithoutRoad();

  int population();

  int funds();

  /** What the city charges for the tool on free land. */
  int costOf(MicropolisTool tool);

  /** The time of the city in weeks. */
  int cityTime();

  /** Whether the player did this since the lesson began. */
  boolean hasDone(PlayerAction action);

  /** The maps of the city, such as crime and traffic. */
  CityOverlays overlays();

  LessonAccounts accounts();
}
