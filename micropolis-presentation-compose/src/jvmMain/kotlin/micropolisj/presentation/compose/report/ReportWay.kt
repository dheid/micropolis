package micropolisj.presentation.compose.report

/** How a report leaves the game. */
internal enum class ReportWay {
  /** The game sends it to the report server, which mails it; it needs no account. */
  SERVER,
  /** The browser opens the public form of the repository; it needs a GitHub account. */
  FORM,
}
