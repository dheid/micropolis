package micropolisj.presentation.compose.highscore

/**
 * The course of the points of a result beside that of the best.
 *
 * @property title what the chart shows
 * @property own the points of every year of the result
 * @property best those of the best result, none for a chart with one line
 * @property ownName the label of the line of the result
 * @property bestName the label of the line of the best
 * @property top the largest number of points, written out
 * @property firstYear the label of the first year
 * @property lastYear the label of the last year
 * @property sentences the same in words
 */
public class HighscoreChartState(
  public val title: String,
  public val own: List<Int>,
  public val best: List<Int>,
  public val ownName: String,
  public val bestName: String,
  public val top: String,
  public val firstYear: String,
  public val lastYear: String,
  public val sentences: List<String>,
)
