package micropolisj.presentation.client.report;

/**
 * A field of the bug report form of the repository ({@code .github/ISSUE_TEMPLATE/bug_report.yml}).
 *
 * @param id the id of the field in the form, which the address of the form fills
 * @param label the label the form shows for it
 * @param value what is filled in
 */
public record IssueField(String id, String label, String value) {}
