package micropolisj.presentation.window;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;

/** Records which windows the menu opens. */
class RecordingMenuWindows implements MenuWindows {
  @Getter private final List<String> opened = new ArrayList<>();

  @Override
  public void newCity() {
    opened.add("new");
  }

  @Override
  public void settings() {
    opened.add("settings");
  }

  @Override
  public void budget() {
    opened.add("budget");
  }

  @Override
  public void evaluation() {
    opened.add("evaluation");
  }

  @Override
  public void graphs() {
    opened.add("graphs");
  }

  @Override
  public void about() {
    opened.add("about");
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
