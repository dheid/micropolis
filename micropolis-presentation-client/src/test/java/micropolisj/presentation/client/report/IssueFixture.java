package micropolisj.presentation.client.report;

final class IssueFixture {
  static final ReportEnvironment ENVIRONMENT =
      new ReportEnvironment("2.2.0 (build abc1234)", "Linux (amd64), Java 25", "German");

  private IssueFixture() {}

  static IssueReport report(String happened, String logs) {
    return new IssueReport(new ProblemDraft(happened, "power", ""), ENVIRONMENT, logs);
  }
}
