package micropolisj.presentation.client.photo;

import lombok.Getter;

/** The picture would have more pixels than {@link PhotoFrame#MAX_PIXELS}. */
public final class PhotoTooLargeException extends Exception {
  private static final long serialVersionUID = 1L;

  @Getter private final long pixels;

  PhotoTooLargeException(long pixels) {
    super("A picture of " + pixels + " pixels is larger than " + PhotoFrame.MAX_PIXELS);
    this.pixels = pixels;
  }
}
