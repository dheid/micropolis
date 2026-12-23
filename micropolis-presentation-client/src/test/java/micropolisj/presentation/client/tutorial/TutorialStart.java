// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.tutorial;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import lombok.Getter;
import lombok.Setter;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.tutorial.lesson.LessonCatalog;

/** The window that lessons are started in, as far as they need it. */
@Getter
final class TutorialStart {
  static final PreparedLesson LESSON = LessonCatalog.ALL.getFirst();
  private final Tutorial tutorial = new Tutorial();
  private final MapView view = new MapView(120, 100, 16);
  private final List<City> played = new ArrayList<>();
  private final List<String> focused = new ArrayList<>();
  @Setter private boolean discarding = true;

  private final TutorialCities cities =
      new TutorialCities(
          () -> new City(new Random(1)),
          () -> CompletableFuture.completedStage(discarding),
          city -> {
            tutorial.cityReplaced();
            played.add(city);
          },
          tutorial,
          view,
          () -> focused.add("map"));
}
