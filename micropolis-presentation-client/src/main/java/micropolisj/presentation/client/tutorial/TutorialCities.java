// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.tutorial;

import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.game.OfferedLesson;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.map.MapViewport;

/** Starting the lessons of the tutorial, each in its own city. */
@RequiredArgsConstructor
public final class TutorialCities {
  private final Supplier<City> cities;
  private final Supplier<CompletionStage<Boolean>> mayDiscard;
  private final Consumer<City> play;
  private final Tutorial tutorial;
  private final MapView view;
  private final Runnable focusMap;

  /**
   * Starts the lesson, after offering to save the current city.
   *
   * @return whether it was started, once the player has decided
   */
  public CompletionStage<Boolean> load(PreparedLesson lesson) {
    return mayDiscard
        .get()
        .thenApply(discard -> {
          if (discard) {
            start(lesson);
          }
          return discard;
        });
  }

  /** Starts the lesson in a new city of its own, which belongs to no file. */
  public void start(PreparedLesson lesson) {
    City city = cities.get();
    lesson.found().accept(city);
    // first, because a new city ends the running lesson
    play.accept(city);
    tutorial.start(lesson.lesson(), watched(city));
    showAtStart(lesson.startPlace().get());
    focusMap.run();
  }

  /** The lesson as the "new city" window offers it. */
  public OfferedLesson offer(PreparedLesson lesson) {
    return new OfferedLesson(lesson.lesson().key(), () -> start(lesson));
  }

  private static LessonCity watched(City city) {
    return new LessonCity(
        city.getCityMap(),
        city.getZoneQuery(),
        city.getPopulation(),
        city.getBudget()::getTotalFunds,
        city.getSimulation().time()::getCityTime,
        city.getSettings()::getOptions,
        city.getCityEvents(),
        city.getMapSource().overlays(),
        new LessonAccounts(city.getBudgetNumbers(), city.getBudget(), city.getBudget().getLoan()));
  }

  // a move of the game, so that it does not count as the move a step asks for
  private void showAtStart(CityLocation place) {
    if (hasSize()) {
      new MapViewport(view).showPlace(place.getX(), place.getY());
      return;
    }
    Runnable[] stop = new Runnable[1];
    stop[0] =
        view.subscribe(() -> {
          if (hasSize()) {
            stop[0].run();
            showAtStart(place);
          }
        });
  }

  private boolean hasSize() {
    return view.getWidth() > 0 && view.getHeight() > 0;
  }
}
