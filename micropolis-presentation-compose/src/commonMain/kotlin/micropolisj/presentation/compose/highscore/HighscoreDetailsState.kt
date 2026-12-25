package micropolisj.presentation.compose.highscore

/**
 * The story of the marked result.
 *
 * @property city the name of the city
 * @property rows what is known, label and value, in a fixed order
 * @property aidsHeading the name of the list of aids
 * @property aids the aids in words
 * @property chart the course of the points, if the result has one
 * @property remove the label of the button that removes the result
 * @property challenge how to pass the result on to a friend, if a friend can play it
 * @property online what is to be said about publishing it, empty for nothing
 * @property publish the label of the button that publishes it, if that is possible
 * @property published how to take it back, if it is on the Internet
 * @property busy whether a request is under way, during which nothing else can be asked
 */
public class HighscoreDetailsState(
  public val city: String,
  public val rows: List<HighscoreDetailState>,
  public val aidsHeading: String,
  public val aids: List<String>,
  public val chart: HighscoreChartState?,
  public val remove: String,
  public val challenge: HighscoreChallengeState? = null,
  public val online: String = "",
  public val publish: String? = null,
  public val published: HighscorePublishedState? = null,
  public val busy: Boolean = false,
)
