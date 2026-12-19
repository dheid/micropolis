package micropolisj.presentation.client.report;

import static micropolisj.presentation.client.report.IssueFixture.ENVIRONMENT;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.InstantSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ProblemReportTest {

  private static final ProblemDraft DRAFT =
      new ProblemDraft("jdoe lost /home/jdoe/a.cty", "jdoe wins", "ask jdoe");

  private final List<URI> opened = new ArrayList<>();
  private boolean browserStarts = true;

  @TempDir private Path home;

  private ProblemReport report(Path directory) {
    return new ProblemReport(
        ENVIRONMENT,
        new Anonymizer("jdoe", "/home/jdoe"),
        "at /home/jdoe/x.jar",
        () -> new byte[] {7},
        new ReportStore(directory, InstantSource.fixed(Instant.EPOCH)),
        address -> {
          opened.add(address);
          return browserStarts;
        });
  }

  @Test
  void removesPersonalDataFromEveryText() {
    assertThat(report(home).prepare(DRAFT))
        .isEqualTo(
            new IssueReport(
                new ProblemDraft("<user> lost <path>", "<user> wins", "ask <user>"),
                ENVIRONMENT,
                "at <path>"));
  }

  @Test
  void opensTheFormWithThePreparedReport() {
    report(home).send(DRAFT, Optional.empty(), /* withCity= */ false);

    assertThat(opened).containsExactly(IssueAddress.uriFor(report(home).prepare(DRAFT)));
  }

  @Test
  void tellsWhetherABrowserStarted() {
    browserStarts = false;

    assertThat(report(home).send(DRAFT, Optional.empty(), /* withCity= */ false).browserOpened())
        .isFalse();
  }

  @Test
  void savesTheReportWithItsAddress() throws IOException {
    SentReport sent = report(home).send(DRAFT, Optional.empty(), /* withCity= */ false);

    assertThat(Files.readString(sent.folder().orElseThrow().resolve("report.md")))
        .contains("<user> wins", sent.address().toString());
  }

  @Test
  void savesTheCityOnlyWhenThePlayerWantsIt() {
    SentReport sent = report(home).send(DRAFT, Optional.empty(), /* withCity= */ true);

    assertThat(sent.folder().orElseThrow().resolve("city.cty")).hasBinaryContent(new byte[] {7});
  }

  @Test
  void opensTheFormEvenIfNothingCanBeSaved() throws IOException {
    Path file = Files.createFile(home.resolve("taken"));

    assertThat(report(file).send(DRAFT, Optional.empty(), /* withCity= */ false).folder())
        .isEmpty();
  }
}
