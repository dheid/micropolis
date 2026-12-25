package micropolisj.presentation.compose.highscore

import micropolisj.presentation.compose.dialog.Fact

/**
 * The story of the marked result.
 *
 * @property city the name of the city
 * @property about where the result stands and the version of the game, a few words each
 * @property facts what is known about the city, in a fixed order
 * @property aids the aids that were used, if any are known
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
  public val about: List<String>,
  public val facts: List<Fact>,
  public val aids: Fact?,
  public val chart: HighscoreChartState?,
  public val remove: String,
  public val challenge: HighscoreChallengeState? = null,
  public val online: String = "",
  public val publish: String? = null,
  public val published: HighscorePublishedState? = null,
  public val busy: Boolean = false,
)
