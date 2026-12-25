package micropolisj.presentation.compose.highscore

/**
 * The facts of the marked row of an online list.
 *
 * @property title whose run it is
 * @property rows the facts
 */
public class OnlineDetailsState(
  public val title: String,
  public val rows: List<HighscoreDetailState>,
)
