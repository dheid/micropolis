package micropolisj.presentation.compose.report

import java.nio.file.Path
import micropolisj.presentation.client.report.ReportParcel

/** Where the player is in the dialog that reports a problem. */
internal sealed interface ReportStep {
  /** The player fills in the form. */
  data object Writing : ReportStep

  /** The [parcel] is on its [way]; [folder] is where it is saved, null before that. */
  class Sending(val parcel: ReportParcel, val way: ReportWay, val folder: Path? = null) : ReportStep

  /** The report was [taken] by the server or a browser, or not. */
  class Done(val sending: Sending, val folder: Path?, val taken: Boolean) : ReportStep
}
