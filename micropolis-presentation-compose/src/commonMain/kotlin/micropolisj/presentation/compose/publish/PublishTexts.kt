package micropolisj.presentation.compose.publish

/**
 * The fixed texts of the dialog.
 *
 * @property intro that nothing is sent before "Publish"
 * @property shownHeading the heading of what everybody sees
 * @property anotherName the button that takes another name
 * @property changeCountry the button that unfolds the countries
 * @property expanded how a screen reader hears that they are unfolded
 * @property collapsed how it hears that they are folded
 * @property searchCountry the label of the search field
 * @property noCountry what is shown when no country matches
 * @property alsoHeading the heading of what is sent besides
 * @property notes that checking takes a while, and that a list keeps one result per player
 * @property privacy the button that opens the privacy policy
 * @property address the address of the privacy policy
 * @property publish the button that sends
 * @property close the button that closes and sends nothing
 */
public class PublishTexts(
  public val intro: String,
  public val shownHeading: String,
  public val anotherName: String,
  public val changeCountry: String,
  public val expanded: String,
  public val collapsed: String,
  public val searchCountry: String,
  public val noCountry: String,
  public val alsoHeading: String,
  public val notes: List<String>,
  public val privacy: String,
  public val address: String,
  public val publish: String,
  public val close: String,
)
