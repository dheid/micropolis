package micropolisj.presentation.client.menu;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.game.MenuWindows;

/** The Help menu: the manual, the lessons of the tutorial and what concerns the program. */
@RequiredArgsConstructor
final class HelpMenu {
  private final MenuCommands commands;
  private final MenuState state;
  private final MenuActions actions;
  private final MenuWindows windows;

  MenuGroup build() {
    List<MenuEntry> entries = new ArrayList<>();
    entries.add(commands.plain("menu.help.manual", actions.get("menu.help.manual")));
    entries.add(new LessonMenu(commands, state, windows).build());
    entries.add(commands.plain("menu.help.updates", actions.get("menu.help.updates")));
    entries.add(commands.plain("menu.help.report", actions.get("menu.help.report")));
    if (state.isSecretsOffered()) {
      entries.add(commands.plain("menu.help.secrets", actions.get("menu.help.secrets")));
    }
    entries.add(commands.plain("menu.help.about", actions.get("menu.help.about")));
    return MenuCommands.group("menu.help", entries);
  }
}
