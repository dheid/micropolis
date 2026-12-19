package micropolisj.presentation.client.report;

import static micropolisj.presentation.client.report.IssueFixture.report;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class IssueReportTest {

  @Test
  void showsEveryFilledFieldUnderItsLabel() {
    assertThat(report("no power", "").text())
        .isEqualTo(
            """
            What happened?
            no power

            Last steps in the game
            ROADS at 1,2: SUCCESS

            Micropolis version
            2.2.0 (build abc1234)

            Operating system
            Linux (amd64), Java 25

            Game language
            German

            Technical details
            City: week 3
            """);
  }
}
