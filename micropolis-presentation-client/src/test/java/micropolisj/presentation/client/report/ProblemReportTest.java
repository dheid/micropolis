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

  private static final String HAPPENED = "jdoe lost /home/jdoe/a.cty";

  private final List<ReportParcel> delivered = new ArrayList<>();
  private final List<URI> opened = new ArrayList<>();

  @TempDir private Path home;

  private ProblemReport report(Path directory) {
    return new ProblemReport(
        ENVIRONMENT,
        new Anonymizer("jdoe", "/home/jdoe"),
        new ReportEvidence(
            "jdoe failed\nat /home/jdoe/x.jar", "jdoe builds", "jdoe plays", "jdoe warns"),
        () -> new byte[] {7},
        new ReportStore(directory, InstantSource.fixed(Instant.EPOCH)),
        delivered::add,
        opened::add);
  }

  private ReportParcel parcel(boolean withCity) {
    return report(home).pack(HAPPENED, " a@example.org ", Optional.empty(), withCity);
  }

  @Test
  void removesPersonalDataFromEveryText() {
    assertThat(report(home).prepare(HAPPENED))
        .isEqualTo(
            new IssueReport(
                "<user> lost <path>",
                "<user> builds",
                ENVIRONMENT,
                "<user> plays",
                "<user> failed\nat <path>\n<user> warns"));
  }

  @Test
  void namesTheErrorWhenThePlayerWroteNothing() {
    assertThat(report(home).prepare(" ").happened()).isEqualTo("<user> failed");
  }

  @Test
  void packsTheReplyAddressBesideTheText() {
    assertThat(parcel(/* withCity= */ false))
        .isEqualTo(new ReportParcel(report(home).prepare(HAPPENED), "a@example.org", List.of()));
  }

  @Test
  void packsTheCityOnlyWhenThePlayerWantsIt() {
    assertThat(parcel(/* withCity= */ true).files())
        .extracting(ReportFile::name)
        .containsExactly("city.cty");
  }

  @Test
  void deliversTheParcel() {
    ReportParcel parcel = parcel(/* withCity= */ false);

    report(home).deliver(parcel);

    assertThat(delivered).containsExactly(parcel);
  }

  @Test
  void opensTheFormWithTheReport() {
    ReportParcel parcel = parcel(/* withCity= */ false);

    report(home).openForm(parcel);

    assertThat(opened).containsExactly(IssueAddress.uriFor(parcel.report()));
  }

  @Test
  void savesTheReportWithTheAddressOfTheForm() throws IOException {
    ReportParcel parcel = parcel(/* withCity= */ false);

    Path folder = report(home).save(parcel).orElseThrow();

    assertThat(Files.readString(folder.resolve("report.md")))
        .contains("<user> builds", IssueAddress.uriFor(parcel.report()).toString());
  }

  @Test
  void tellsThatNothingCouldBeSaved() throws IOException {
    Path file = Files.createFile(home.resolve("taken"));

    assertThat(report(file).save(parcel(/* withCity= */ false))).isEmpty();
  }
}
