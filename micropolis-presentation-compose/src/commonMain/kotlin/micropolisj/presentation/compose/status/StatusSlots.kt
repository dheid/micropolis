package micropolisj.presentation.compose.status

/** The longest forms of the values of the status bar, which give each value its room. */
public data class StatusSlots(
  val dates: List<String>,
  val funds: List<String>,
  val cashFlows: List<String>,
  val populations: List<String>,
  val winds: List<String> = emptyList(),
)
