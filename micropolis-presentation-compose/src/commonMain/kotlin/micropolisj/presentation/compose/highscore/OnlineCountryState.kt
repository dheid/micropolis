package micropolisj.presentation.compose.highscore

import micropolisj.presentation.compose.publish.PublishCountry

/**
 * The choice of the country of a list, folded below a button.
 *
 * @property label the button, which names the chosen country
 * @property expanded what a screen reader hears while the choice is open
 * @property collapsed what it hears while it is folded
 * @property search the name of the search field
 * @property noMatch what it says if no country matches
 * @property countries all countries
 * @property matching the countries whose name holds a text
 * @property chosen the code of the chosen country, empty for none
 */
public class OnlineCountryState(
  public val label: String,
  public val expanded: String,
  public val collapsed: String,
  public val search: String,
  public val noMatch: String,
  public val countries: List<PublishCountry>,
  public val matching: (String) -> List<PublishCountry>,
  public val chosen: String,
)
