package micropolisj.presentation.client.report;

/** Takes reports to the developers without an account of the player. */
@FunctionalInterface
public interface ReportService {
  /** Sends the report, which takes a while, and tells whether it arrived. */
  boolean deliver(ReportParcel parcel);
}
