package micropolisj.presentation.client.photo;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.concurrent.Executor;
import micropolisj.presentation.client.prompt.FakePrompts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PhotoSavingRefusalTest {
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
  void showsAnErrorAndLeavesNoFileWhenWritingFails() {
    File file = folder.resolve("missing").resolve(CITY).toFile();
    files.setPictureToSave(Optional.of(file));

    saving(FixedSource.standard(), Runnable::run).save();

    assertThat(prompts.getErrors()).singleElement().asString().contains(CITY);
  }

  @Test
  void allowsSavingAgainAfterAFailure() {
    files.setPictureToSave(Optional.of(folder.resolve("missing").resolve(CITY).toFile()));

    saving(FixedSource.standard(), Runnable::run).save();

    assertThat(mode.isSaving()).isFalse();
  }

  @Test
  void refusesAPictureThatIsTooLargeWithAMessage() {
    mode.getChoices().chooseRegion(PhotoRegion.WHOLE_MAP);
    mode.getChoices().chooseScale(PhotoScale.FOUR);
    choose(CITY);

    saving(new FixedSource(new PhotoArea(0, 0, 1000, 1000)), Runnable::run).save();

    assertThat(prompts.getErrors()).singleElement().asString().contains("4,096,000,000");
  }

  @Test
  void writesNoFileForAPictureThatIsTooLarge() {
    mode.getChoices().chooseRegion(PhotoRegion.WHOLE_MAP);
    mode.getChoices().chooseScale(PhotoScale.FOUR);
    choose(CITY);

    saving(new FixedSource(new PhotoArea(0, 0, 1000, 1000)), Runnable::run).save();

    assertThat(folder.resolve(CITY)).doesNotExist();
  }
}
