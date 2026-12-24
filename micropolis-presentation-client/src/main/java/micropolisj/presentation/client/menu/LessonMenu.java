package micropolisj.presentation.client.menu;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.game.HelpWindows;
import micropolisj.presentation.client.tutorial.Lesson;
import micropolisj.presentation.client.tutorial.PreparedLesson;
import micropolisj.presentation.client.tutorial.lesson.LessonCatalog;

/**
 * The submenu of Help that starts a lesson of the tutorial: each lesson, the finished ones marked.
 * The first has the shortcut of the tutorial.
 */
@RequiredArgsConstructor
final class LessonMenu {
  private static final String KEY = "menu.help.tutorial";

  private final MenuCommands commands;
  private final MenuState state;
  private final HelpWindows windows;

  MenuGroup build() {
    List<MenuEntry> entries = new ArrayList<>();
    for (PreparedLesson lesson : LessonCatalog.ALL) {
      entries.add(entry(lesson.lesson(), entries.size() + 1));
    }
    return MenuCommands.group(KEY, entries);
  }

  private MenuEntry entry(Lesson lesson, int number) {
    String title = STRINGS.getString(lesson.titleKey());
    return commands.named(
        lesson.key(),
        state.getFinishedLessons().contains(lesson.key())
            ? MessageFormat.format(STRINGS.getString(KEY + ".finished"), title)
            : title,
        MenuCommands.shortcut(KEY + "." + number),
        () -> windows.tutorial(lesson.key()));
  }
}
