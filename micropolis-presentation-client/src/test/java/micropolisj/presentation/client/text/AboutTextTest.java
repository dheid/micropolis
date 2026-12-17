package micropolisj.presentation.client.text;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Locale;
import micropolisj.gameplay.build.BuildInfo;
import org.junit.jupiter.api.Test;

/** What the About dialog says about the version, the system and where it links to. */
class AboutTextTest {

  private final AboutText text =
      new AboutText(
          new BuildInfo("2.2.0", "69b9309"),
          new RuntimeInfo("25.0.1", "Vendor", "Linux 6.1 (amd64)"),
          Locale.US);

  @Test
  void namesVersionAndBuildInTheFirstLine() {
    assertThat(text.versionLine()).startsWith("Version 2.2.0 (Build 69b9309)");
  }

  @Test
  void namesJavaAndSystemInTheSecondLine() {
    assertThat(text.versionLine()).endsWith("Java 25.0.1, Vendor · Linux 6.1 (amd64)");
  }

  @Test
  void showsAnUnknownBuildAsUnknown() {
    AboutText unknown =
        new AboutText(
            new BuildInfo(BuildInfo.UNKNOWN, BuildInfo.UNKNOWN),
            new RuntimeInfo("25", "V", "OS"),
            Locale.US);

    assertThat(unknown.versionLine()).startsWith("Version unknown (Build unknown)");
  }

  @Test
  void reportsVersionBuildJavaAndSystemInEnglish() {
    assertThat(text.report())
        .isEqualTo("MicropolisJ 2.2.0 (build 69b9309)\nJava 25.0.1, Vendor\nLinux 6.1 (amd64)");
  }

  @Test
  void linksToTheWebsiteTheManualAndTheRepositoryPages() {
    assertThat(text.getLinks())
        .extracting(AboutLink::labelKey)
        .containsExactly(
            "about.link.website",
            "about.link.manual",
            "about.link.source",
            "about.link.issues",
            "about.link.releases");
  }

  @Test
  void linksTheManualInTheLanguageOfThePlayer() {
    assertThat(text.getLinks().get(1).address()).isEqualTo(ManualAddress.forLocale(Locale.US));
  }

  @Test
  void linksTheIssueFormOfTheRepository() {
    assertThat(text.getLinks().get(3).address())
        .isEqualTo("https://github.com/dheid/micropolis/issues/new/choose");
  }

  @Test
  void describesTheRunningGame() {
    assertThat(AboutText.current().report()).startsWith("MicropolisJ ");
  }

  @Test
  void keepsTheLinksUnmodifiable() {
    List<AboutLink> links = text.getLinks();

    assertThatThrownBy(links::clear).isInstanceOf(UnsupportedOperationException.class);
  }
}
