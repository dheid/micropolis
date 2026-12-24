package micropolisj.presentation.client.photo;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.concurrent.Executor;
import micropolisj.presentation.client.prompt.FakePrompts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PhotoSavingTest {
  private static final ResourceBundle STRINGS =
      ResourceBundle.getBundle("strings.GuiStrings", Locale.ENGLISH);

  private static final String CITY = "city.png";

  @TempDir private Path folder;
  private final PhotoMode mode = new PhotoMode();
  private final FakePrompts prompts = new FakePrompts();
  private final FakePictureFiles files = new FakePictureFiles();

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
  void writesThePictureToTheChosenFile() throws Exception {
    File file = choose(CITY);

    saving(FixedSource.standard(), Runnable::run).save();

    assertThat(Files.readAllBytes(file.toPath())).isEqualTo(FixedSource.DRAWN);
  }

  @Test
  void addsThePngSuffix() {
    choose("city");

    saving(FixedSource.standard(), Runnable::run).save();

    assertThat(folder.resolve(CITY)).exists();
  }

  @Test
  void writesNothingWhenThePlayerLeavesTheDialog() {
    files.setPictureToSave(Optional.empty());

    saving(FixedSource.standard(), Runnable::run).save();

    assertThat(folder.toFile().list()).isEmpty();
  }

  @Test
  void showsTheNameOfTheFileAfterwards() {
    choose(CITY);

    saving(FixedSource.standard(), Runnable::run).save();

    assertThat(mode.getStatus()).isEqualTo("Saved the picture " + CITY + ".");
  }

  @Test
  void showsNothingWhenThePlayerLeavesTheDialog() {
    files.setPictureToSave(Optional.empty());

    saving(FixedSource.standard(), Runnable::run).save();

    assertThat(mode.getStatus()).isEmpty();
  }

  @Test
  void allowsSavingAgainAfterwards() {
    choose(CITY);

    saving(FixedSource.standard(), Runnable::run).save();

    assertThat(mode.isSaving()).isFalse();
  }
}
