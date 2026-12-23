package micropolisj.presentation.client.menu;

import static java.util.concurrent.CompletableFuture.completedStage;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletionStage;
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
  public CompletionStage<Boolean> tutorial(String lessonKey) {
    opened.add(lessonKey);
    return completedStage(true);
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
