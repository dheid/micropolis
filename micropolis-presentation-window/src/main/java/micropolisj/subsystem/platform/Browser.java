package micropolisj.subsystem.platform;

import java.net.URI;

/** The web browser of the player. */
@FunctionalInterface
public interface Browser {

  /** Opens the address and tells whether a browser could be started. */
  boolean open(URI address);
}
