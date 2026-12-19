package micropolisj.presentation.compose.report

/** What the player wrote and chose in the form that reports a problem. */
public data class ReportInput(
  public val happened: String = "",
  public val reply: String = "",
  public val withPicture: Boolean = false,
  public val withCity: Boolean = true,
)
