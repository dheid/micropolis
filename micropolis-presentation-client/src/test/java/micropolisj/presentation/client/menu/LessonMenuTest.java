// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.menu;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import micropolisj.presentation.client.keys.Shortcut;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The choice of lessons under Help, Tutorial. */
class LessonMenuTest {
  @TempDir private Path autosaves;

  private static List<MenuCommand> lessons(MainMenuFixture game) {
    return game.group("menu.help").entries().stream()
        .filter(MenuGroup.class::isInstance)
        .map(MenuGroup.class::cast)
        .flatMap(group -> group.entries().stream())
        .map(MenuCommand.class::cast)
        .toList();
  }

  @Test
  void namesEveryLessonInTheOrderTheyAreOffered() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    assertThat(lessons(game))
        .extracting(MenuCommand::label)
        .containsExactly("Getting Started", "Money", "Safety", "Pollution and Traffic");
  }

  @Test
  void startsTheChosenLesson() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    lessons(game).get(1).action().run();

    assertThat(game.getWindows().getOpened()).containsExactly("tutorial.money");
  }

  @Test
  void marksAFinishedLessonWithASignAndAWord() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    game.getState().showFinishedLessons(Set.of("tutorial.money"));

    assertThat(lessons(game)).extracting(MenuCommand::label).contains("✓ Money (Finished)");
  }

  @Test
  void givesEveryLessonAShortcutOfItsOwnAndTheFirstThatOfTheTutorial() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    assertThat(lessons(game))
        .extracting(MenuCommand::shortcut)
        .containsExactly(
            Shortcut.parse("ctrl shift W"),
            Shortcut.parse("ctrl shift 7"),
            Shortcut.parse("ctrl shift 8"),
            Shortcut.parse("ctrl shift 9"));
  }
}
