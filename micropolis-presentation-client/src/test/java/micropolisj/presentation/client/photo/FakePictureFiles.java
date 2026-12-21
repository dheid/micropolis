package micropolisj.presentation.client.photo;

import java.io.File;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import lombok.Setter;

/** Answers the question for the picture file the way a test tells it to, at once. */
final class FakePictureFiles implements PictureFiles {
  @Setter private Optional<File> pictureToSave = Optional.empty();

  @Override
  public CompletionStage<Optional<File>> choosePictureToSave() {
    return CompletableFuture.completedStage(pictureToSave);
  }
}
