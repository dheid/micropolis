package micropolisj.presentation.client.report;

import java.net.URI;
import java.util.List;

/**
 * A report ready to be sent.
 *
 * @param replyTo the e-mail address for questions, empty if the player wants none; it is not part
 *     of the text, because that may become public
 */
public record ReportParcel(IssueReport report, String replyTo, List<ReportFile> files) {
  public ReportParcel {
    files = List.copyOf(files);
  }

  /** The address of the public form with the report filled in. */
  public URI formAddress() {
    return IssueAddress.uriFor(report);
  }

  public boolean hasPicture() {
    return has(ReportFile.PICTURE);
  }

  public boolean hasCity() {
    return has(ReportFile.CITY);
  }

  private boolean has(String field) {
    return files.stream().anyMatch(file -> file.field().equals(field));
  }
}
