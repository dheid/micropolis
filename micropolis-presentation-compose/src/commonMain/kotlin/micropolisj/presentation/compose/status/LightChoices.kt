package micropolisj.presentation.compose.status

/** The pictures of the segments for the light of the map. */
public enum class LightIcon {
  CLOCK,
  SUN,
  MOON,
}

/**
 * One segment for the light of the map: its [name] (also what a screen reader says), its [icon],
 * whether it is the [selected] one, and what a click does.
 */
public class LightChoice(
  public val name: String,
  public val icon: LightIcon,
  public val selected: Boolean,
  public val onChoose: () -> Unit,
)

/**
 * The segmented control for the light of the map: the [label] of the group and its [choices]. While
 * [unavailable] is not empty, the segments are disabled and it tells why.
 */
public class LightChoices(
  public val label: String,
  public val choices: List<LightChoice>,
  public val unavailable: String = "",
)
