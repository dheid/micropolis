package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import org.junit.jupiter.api.Test;

class DesktopBrowserTest {

  @Test
  void reportsThatNoBrowserStartsWithoutADesktop() {
    assertThat(new DesktopBrowser().open(URI.create("https://example.org"))).isFalse();
  }
}
