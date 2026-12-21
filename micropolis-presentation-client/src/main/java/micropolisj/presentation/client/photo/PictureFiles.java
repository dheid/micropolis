package micropolisj.presentation.client.photo;

import java.io.File;
import java.util.Optional;
import java.util.concurrent.CompletionStage;

/** Asks the player for the file that a picture is saved to. */
@FunctionalInterface
public interface PictureFiles {
  /** Asks for the PNG file that a picture of the city is saved to; empty if the player declines. */
  CompletionStage<Optional<File>> choosePictureToSave();
}
