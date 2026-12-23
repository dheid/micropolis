package micropolisj.presentation.window;

import static java.util.concurrent.CompletableFuture.completedStage;

import androidx.compose.ui.graphics.ImageBitmap;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletionStage;
import lombok.Getter;
import micropolisj.presentation.client.loop.WindowEvents;
import micropolisj.presentation.compose.Appearance;
import micropolisj.presentation.compose.dialog.DialogHost;
import micropolisj.presentation.compose.title.TitleScreen;
import micropolisj.presentation.compose.window.GameWindow;
import micropolisj.presentation.compose.window.GameWindowParts;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/** A window that shows nothing and records what the game asks of it. */
@NullMarked
class FakeGameWindow implements GameWindow {
  private final DialogHost dialogs = new DialogHost();
  private final TitleScreen titleScreen = new TitleScreen();
  private final List<String> titles = new ArrayList<>();
  @Getter private final FakeWindowArea area = new FakeWindowArea();
  @Getter private boolean closed;
  private @Nullable WindowEvents events;
  private @Nullable GameWindowParts parts;

  @Override
  public DialogHost getDialogs() {
    return dialogs;
  }

  @Override
  public TitleScreen getTitleScreen() {
    return titleScreen;
  }

  @Override
  public Appearance getAppearance() {
    return (theme, zoom) -> {};
  }

  @Override
  public CompletionStage<@Nullable ImageBitmap> picture() {
    return completedStage(null);
  }

  @Override
  public void layOut(GameWindowParts windowParts, WindowEvents windowEvents) {
    parts = windowParts;
    events = windowEvents;
  }

  @Override
  public void showLanguage(Locale locale) {
    // the language shows in no test
  }

  @Override
  public void showTitle(String title) {
    titles.add(title);
  }

  @Override
  public String describeDisplay() {
    return "none";
  }

  @Override
  public void requestClose() {
    if (events != null) {
      events.closeRequested();
    }
  }

  @Override
  public void close() {
    closed = true;
  }

  List<String> getTitles() {
    return List.copyOf(titles);
  }

  /** The parts the game laid out. */
  GameWindowParts getParts() {
    if (parts == null) {
      throw new IllegalStateException("The window was not laid out");
    }
    return parts;
  }

  /** The reactions the game gave with its parts. */
  WindowEvents getEvents() {
    if (events == null) {
      throw new IllegalStateException("The window was not laid out");
    }
    return events;
  }
}
