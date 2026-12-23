// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.tutorial;

import static micropolisj.presentation.client.tutorial.TutorialStart.LESSON;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** What the map shows when a lesson starts. */
class TutorialStartPlaceTest {
  private final TutorialStart window = new TutorialStart();
  private final MapView view = window.getView();
  private final Tutorial tutorial = window.getTutorial();

  private int shownColumn() {
    return view.tileAt(view.getWidth() / 2, view.getHeight() / 2).getX();
  }

  @Test
  void centersTheStartPlace() {
    view.resize(320, 240);

    window.getCities().start(LESSON);

    assertThat(shownColumn()).isEqualTo(LESSON.startPlace().get().getX());
  }

  @Test
  void centersTheStartPlaceOnceTheViewHasASize() {
    window.getCities().start(LESSON);

    view.resize(320, 240);

    assertThat(shownColumn()).isEqualTo(LESSON.startPlace().get().getX());
  }

  @Test
  void centersItOnlyOnce() {
    window.getCities().start(LESSON);
    view.resize(320, 240);
    view.scrollBy(160, 0);

    view.resize(352, 240);

    assertThat(shownColumn()).isGreaterThan(LESSON.startPlace().get().getX());
  }

  @Test
  void isNoMoveOfThePlayer() {
    view.resize(320, 240);
    TutorialReports.watch(tutorial, view, new WatchedWindow(PlayerAction.MOVED_MAP).getViews());
    PreparedLesson awaitsAMove =
        new PreparedLesson(
            SampleLesson.only(SampleLesson.LOOK), LESSON.found(), LESSON.startPlace());

    window.getCities().start(awaitsAMove);

    assertThat(tutorial.getStep()).map(ShownStep::completed).contains(false);
  }
}
