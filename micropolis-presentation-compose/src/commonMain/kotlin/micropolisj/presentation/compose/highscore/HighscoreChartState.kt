package micropolisj.presentation.compose.highscore

/**
 * The course of the points of a result beside that of the best of its board.
 *
 * @property title what the chart shows
 * @property own the points of every year of the result, the oldest first
 * @property best those of the best result, none if the chart has one line
 * @property bestName the label of the line of the best
 * @property firstYear the label of the first year
 * @property lastYear the label of the last year
 * @property sentences the same in words for a screen reader, one sentence for each line
 */
public class HighscoreChartState(
  public val title: String,
  public val own: List<Int>,
  public val best: List<Int>,
  public val bestName: String,
  public val firstYear: String,
  public val lastYear: String,
  public val sentences: List<String>,
)
