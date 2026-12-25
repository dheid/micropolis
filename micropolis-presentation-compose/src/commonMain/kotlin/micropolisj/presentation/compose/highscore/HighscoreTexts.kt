package micropolisj.presentation.compose.highscore

/**
 * The fixed texts of the list.
 *
 * @property list the name of the list for screen readers
 * @property rank the heading of the places
 * @property value the heading of the values
 * @property city the heading of the city names
 * @property date the heading of the days
 * @property thisCity the mark of the results of the city being played
 * @property online the heading of what the online lists say about a result; without one it stands
 *   behind the name
 */
public class HighscoreTexts(
  public val list: String,
  public val rank: String,
  public val value: String,
  public val city: String,
  public val date: String,
  public val thisCity: String,
  public val online: String = "",
)
