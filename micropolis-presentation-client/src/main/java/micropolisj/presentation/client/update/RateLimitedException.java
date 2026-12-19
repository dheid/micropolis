package micropolisj.presentation.client.update;

import java.io.IOException;

/** The server of the releases allows no more requests for now. */
public final class RateLimitedException extends IOException {
  private static final long serialVersionUID = 1L;

  public RateLimitedException() {
    super("The release server refuses more requests for now");
  }
}
