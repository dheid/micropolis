package micropolisj.presentation.client.menu;

import static java.util.concurrent.CompletableFuture.completedStage;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletionStage;
import lombok.Getter;
import micropolisj.presentation.client.game.HelpWindows;

/** Records which windows the items of the Help menu open. */
@Getter
class RecordingHelpWindows implements HelpWindows {
  private final List<String> opened = new ArrayList<>();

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
  public void about() {
    opened.add("about");
  }
}
