package micropolisj.presentation.client.photo;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.text.MessageFormat;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.persistence.AtomicFile;
import micropolisj.presentation.client.persistence.SimulationPause;
import micropolisj.presentation.client.prompt.UserPrompts;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.text.LocalizedNumbers;
import org.jspecify.annotations.Nullable;

/**
 * Saves the picture that photo mode describes to a file the player chooses. The picture is made and
 * written on {@code background}, which is safe because the simulation stands still in photo mode;
 * the answer to the player comes back on {@code ui}.
 */
@RequiredArgsConstructor
public final class PhotoSaving {
  private final PhotoMode mode;
  private final PhotoSource source;
  private final Supplier<PhotoCaption> captions;
  private final UserPrompts prompts;
  private final PictureFiles files;
  private final ResourceBundle strings;
  private final Executor background;
  private final Executor ui;

  /**
   * Makes photo mode work: it halts the simulation while it is on, and its button saves pictures of
   * {@code source}, written on {@code background} and answered on {@code ui}.
   */
  public static void connect(
      PhotoMode mode,
      PhotoSource source,
      Supplier<PhotoCaption> captions,
      UserPrompts prompts,
      PictureFiles files,
      SimulationPause pause,
      Executor background,
      Executor ui) {
    new PhotoPause(mode, pause);
    PhotoSaving saving =
        new PhotoSaving(mode, source, captions, prompts, files, GuiStrings.STRINGS, background, ui);
    mode.setSaver(saving::save);
  }

  /** Asks for the file, then writes the picture off the UI thread. */
  public CompletionStage<@Nullable Void> save() {
    if (mode.isSaving()) {
      return CompletableFuture.completedStage(null);
    }
    PhotoFrame frame = captioned(mode.getChoices().frameOf(source));
    try {
      frame.requireAllowed();
    } catch (PhotoTooLargeException refused) {
      return prompts.showError(text("photo.too_large", refused.getPixels(), PhotoFrame.MAX_PIXELS));
    }
    mode.startSaving();
    return files
        .choosePictureToSave()
        .thenCompose(chosen -> write(chosen.map(PhotoFileNames::withExtension), frame));
  }

  /** The frame with the band of the caption, if the player chose it, as the city is now. */
  private PhotoFrame captioned(PhotoFrame frame) {
    if (!mode.getChoices().isWithCaption()) {
      return frame;
    }
    String line = captions.get().line(LocalizedNumbers.gameLocale());
    return frame.with(new PhotoBand(line, source.bandHeight(line, frame)));
  }

  private CompletionStage<@Nullable Void> write(Optional<File> chosen, PhotoFrame frame) {
    if (chosen.isEmpty()) {
      mode.finishSaving("");
      return CompletableFuture.completedStage(null);
    }
    File file = chosen.get();
    return CompletableFuture.runAsync(() -> writeTo(file, frame), background)
        .handleAsync((done, failure) -> finish(file, failure), ui)
        .thenCompose(answer -> answer);
  }

  private void writeTo(File file, PhotoFrame frame) {
    try {
      byte[] picture = source.picture(frame);
      AtomicFile.write(file.toPath(), out -> out.write(picture));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write picture " + file, e);
    }
  }

  private CompletionStage<@Nullable Void> finish(File file, @Nullable Throwable failure) {
    if (failure == null) {
      mode.finishSaving(text("photo.saved", file.getName()));
      return CompletableFuture.completedStage(null);
    }
    mode.finishSaving("");
    Throwable cause = failure.getCause() == null ? failure : failure.getCause();
    return prompts.showError(text("photo.save_failed", file.getName(), reason(cause)));
  }

  private static String reason(Throwable cause) {
    Throwable root = cause.getCause() == null ? cause : cause.getCause();
    String message = root.getMessage();
    return message == null ? root.getClass().getSimpleName() : message;
  }

  private String text(String key, Object... arguments) {
    return new MessageFormat(strings.getString(key), strings.getLocale()).format(arguments);
  }
}
