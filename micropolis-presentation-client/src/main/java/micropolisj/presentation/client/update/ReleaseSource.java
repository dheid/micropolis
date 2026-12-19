package micropolisj.presentation.client.update;

import java.io.IOException;

/** Where the description of the latest release comes from. */
@FunctionalInterface
public interface ReleaseSource {

  /**
   * The JSON of the latest release, which takes a while.
   *
   * @throws RateLimitedException if the server refuses more requests for now
   * @throws IOException if there is no usable answer
   */
  String latestRelease() throws IOException;
}
