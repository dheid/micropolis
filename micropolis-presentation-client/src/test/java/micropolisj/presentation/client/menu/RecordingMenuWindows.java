package micropolisj.presentation.client.menu;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import micropolisj.presentation.client.game.MenuWindows;

/** Records which windows the menu items open. */
@Getter
final class RecordingMenuWindows implements MenuWindows {
  private final List<String> opened = new ArrayList<>();

  @Override
  public void newCity() {
    opened.add("new");
  }

  @Override
  public void budget() {
    opened.add("budget");
  }

  @Override
  public void settings() {
    opened.add("settings");
  }

  @Override
  public void rules() {
    opened.add("rules");
  }

  @Override
  public void about() {
    opened.add("about");
  }

  @Override
  public void manual() {
    opened.add("manual");
  }

  @Override
  public void tutorial() {
    opened.add("tutorial");
  }

  @Override
  public void checkForUpdates() {
    opened.add("updates");
  }

  @Override
  public void reportProblem() {
    opened.add("report");
  }

  @Override
  public void secrets() {
    opened.add("secrets");
  }

  @Override
  public void exit() {
    opened.add("exit");
  }
}
