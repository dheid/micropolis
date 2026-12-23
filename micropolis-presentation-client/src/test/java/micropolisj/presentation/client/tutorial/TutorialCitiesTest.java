// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.tutorial;

import static micropolisj.presentation.client.tutorial.TutorialStart.LESSON;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** Starting a lesson in a city of its own. */
class TutorialCitiesTest {
  private final TutorialStart window = new TutorialStart();
  private final TutorialCities cities = window.getCities();
  private final Tutorial tutorial = window.getTutorial();

  @Test
  void runsTheLesson() {
    cities.start(LESSON);

    assertThat(tutorial.getStep()).map(ShownStep::lesson).contains(LESSON.lesson());
  }

  @Test
  void playsTheCityOfTheLesson() {
    cities.start(LESSON);

    assertThat(window.getPlayed())
        .singleElement()
        .extracting(city -> city.getSettings().getOptions().mode())
        .isEqualTo(GameMode.MODERN);
  }

  @Test
  void startsAgainOnAFreshMap() {
    cities.start(LESSON);

    cities.load(LESSON);

    assertThat(window.getPlayed()).hasSize(2).doesNotHaveDuplicates();
  }

  @Test
  void keepsRunningAfterARestart() {
    cities.start(LESSON);

    cities.load(LESSON);

    assertThat(tutorial.getStep()).isPresent();
  }

  @Test
  void leavesTheCityThePlayerKeeps() {
    window.setDiscarding(false);

    cities.load(LESSON);

    assertThat(window.getPlayed()).isEmpty();
  }

  @Test
  void givesTheFocusToTheMap() {
    cities.start(LESSON);

    assertThat(window.getFocused()).containsExactly("map");
  }
}
