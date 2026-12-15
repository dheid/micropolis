package micropolisj.presentation.window;

import javax.swing.JMenu;
import javax.swing.JMenuItem;
import lombok.Getter;
import micropolisj.presentation.client.prompt.ErrorReporter;
import micropolisj.presentation.client.setting.RecentCities;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.tool.ToolOutcome;

/** The menu bar of a game without windows. */
@Getter
class MenuBarFixture {
  private final GameFixture game = new GameFixture();
  private final RecordingMenuWindows windows = new RecordingMenuWindows();
  private final ToolOutcome strokes =
      new ToolOutcome(
          () -> game.city().getToolTarget(),
          () -> game.city().getCityMap(),
          new RecordingToolFeedback());
  private final MainMenuBar bar =
      new MainMenuBar(
          game.getActions(),
          PreferencesFixture.preferencesOf(game),
          game.getFiles(),
          game.getRestore(),
          new RecentCities(game.getSettings(), () -> {}),
          game.getZoom(),
          windows,
          strokes,
          new MenuItems(new ErrorReporter(game.getPrompts(), () -> {})));

  JMenuItem item(String menuKey, String itemKey) {
    String menuLabel = GuiStrings.STRINGS.getString(menuKey);
    String itemLabel = GuiStrings.STRINGS.getString(itemKey);
    for (int m = 0; m < bar.getMenuCount(); m++) {
      JMenu menu = bar.getMenu(m);
      for (int i = 0; menu.getText().equals(menuLabel) && i < menu.getItemCount(); i++) {
        JMenuItem item = menu.getItem(i);
        if (item != null && item.getText().equals(itemLabel)) {
          return item;
        }
      }
    }
    throw new AssertionError(itemKey);
  }
}
