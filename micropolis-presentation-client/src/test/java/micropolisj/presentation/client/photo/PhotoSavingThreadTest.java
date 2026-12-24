package micropolisj.presentation.client.photo;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.concurrent.Executor;
import micropolisj.presentation.client.prompt.FakePrompts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PhotoSavingThreadTest {
  private static final ResourceBundle STRINGS =
      ResourceBundle.getBundle("strings.GuiStrings", Locale.ENGLISH);

  private static final String CITY = "city.png";

  @TempDir private Path folder;
  private final PhotoMode mode = new PhotoMode();
  private final FakePrompts prompts = new FakePrompts();
  private final FakePictureFiles files = new FakePictureFiles();
  private final List<Runnable> background = new ArrayList<>();
  private final Executor queued = background::add;

  private PhotoSaving saving(PhotoSource source, Executor writer) {
    return new PhotoSaving(
        mode, source, () -> Captions.CITY, prompts, files, STRINGS, writer, Runnable::run);
  }

  private File choose(String name) {
    File file = folder.resolve(name).toFile();
    files.setPictureToSave(Optional.of(file));
    return file;
  }

  @Test
  void writesOnTheBackgroundExecutorOnly() {
    choose(CITY);

    saving(FixedSource.standard(), queued).save();

    assertThat(folder.resolve(CITY)).doesNotExist();
  }

  @Test
  void writesWhenTheBackgroundExecutorRuns() {
    choose(CITY);
    saving(FixedSource.standard(), queued).save();

    background.forEach(Runnable::run);

    assertThat(folder.resolve(CITY)).exists();
  }

  @Test
  void blocksAnotherPictureWhileOneIsWritten() {
    choose(CITY);
    saving(FixedSource.standard(), queued).save();

    assertThat(mode.isSaving()).isTrue();
  }
}
