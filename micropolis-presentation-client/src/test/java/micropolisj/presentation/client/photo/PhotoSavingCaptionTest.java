package micropolisj.presentation.client.photo;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;
import micropolisj.presentation.client.prompt.FakePrompts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PhotoSavingCaptionTest {
  @TempDir private Path folder;
  private final PhotoMode mode = new PhotoMode();
  private final FakePictureFiles files = new FakePictureFiles();
  private final RecordingSource source = new RecordingSource();

  private void save() {
    files.setPictureToSave(Optional.of(folder.resolve("city.png").toFile()));
    new PhotoSaving(
            mode,
            source,
            () -> Captions.CITY,
            new FakePrompts(),
            files,
            ResourceBundle.getBundle("strings.GuiStrings", Locale.ENGLISH),
            Runnable::run,
            Runnable::run)
        .save();
  }

  @Test
  void drawsNoBandAtFirst() {
    save();

    assertThat(source.getDrawn().band()).isEqualTo(PhotoBand.NONE);
  }

  @Test
  void drawsTheBandWithTheCaptionWhenChosen() {
    mode.getChoices().includeCaption(true);

    save();

    assertThat(source.getDrawn().band())
        .isEqualTo(new PhotoBand(Captions.CITY.line(Locale.getDefault()), FixedSource.BAND));
  }
}
