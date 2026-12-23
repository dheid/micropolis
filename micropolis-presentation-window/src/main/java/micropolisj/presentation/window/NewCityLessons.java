// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.window;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import micropolisj.foundation.view.MapSource;
import micropolisj.presentation.client.game.NewCityChoice;
import micropolisj.presentation.client.game.OfferedLesson;
import micropolisj.presentation.client.setting.LessonList;
import micropolisj.presentation.client.tutorial.PreparedLesson;
import micropolisj.presentation.client.tutorial.TutorialCities;
import micropolisj.presentation.client.tutorial.lesson.LessonCatalog;
import micropolisj.presentation.compose.newcity.NewCityLesson;
import micropolisj.presentation.compose.newcity.NewCityTutorial;

/** The lessons of the tutorial as the "new city" dialog lists them. */
final class NewCityLessons {
  private NewCityLessons() {}

  /** Each lesson with its map and whether it is finished; the first unfinished one selected. */
  static NewCityTutorial listed(
      TutorialCities tutorials,
      LessonList lessons,
      Function<PreparedLesson, MapSource> maps,
      NewCityChoice choice) {
    List<String> keys = new ArrayList<>();
    List<NewCityLesson> offered = new ArrayList<>();
    for (PreparedLesson lesson : LessonCatalog.ALL) {
      offered.add(row(tutorials.offer(lesson), lessons, () -> maps.apply(lesson), choice));
      keys.add(lesson.lesson().key());
    }
    return new NewCityTutorial(
        choice.isTutorialSuggested(), offered, lessons.firstUnfinished(keys));
  }

  private static NewCityLesson row(
      OfferedLesson start, LessonList lessons, Supplier<MapSource> map, NewCityChoice choice) {
    return new NewCityLesson(
        start.key(),
        lessons.getFinished().contains(start.key()),
        map,
        () -> choice.startTutorial(start));
  }
}
