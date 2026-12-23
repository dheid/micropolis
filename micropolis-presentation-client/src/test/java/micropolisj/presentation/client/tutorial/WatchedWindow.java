package micropolisj.presentation.client.tutorial;

import java.util.List;
import lombok.Getter;
import micropolisj.presentation.client.layout.WindowViews;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.map.MapViewport;

/** A window of 800 x 600 pixels on a city, whose tutorial waits for one thing the player does. */
@Getter
final class WatchedWindow {
  private static final int TILE = 16;

  private final LessonTown town = new LessonTown();
  private final MapView view =
      new MapView(
          town.getCity().getCityMap().getWidth(), town.getCity().getCityMap().getHeight(), TILE);
  private final WindowViews views;

  WatchedWindow(PlayerAction awaited) {
    view.resize(800, 600);
    views = new WindowViews(town.getCity().getMapSource(), new MapViewport(view));
    TutorialReports.watch(town.getTutorial(), view, views);
    town.start(
        new Lesson(
            "watched",
            List.of(
                new LessonStep("watched.step", null, city -> city.hasDone(awaited), List.of()))));
  }

  /** Whether the player did the awaited thing. */
  boolean hasSeenIt() {
    return town.shown().completed();
  }
}
