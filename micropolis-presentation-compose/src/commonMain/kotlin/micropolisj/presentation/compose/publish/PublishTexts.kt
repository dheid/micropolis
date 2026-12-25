package micropolisj.presentation.compose.publish

/**
 * The fixed texts of the dialog.
 *
 * @property intro that nothing is sent before "Publish"
 * @property shownHeading the heading of what everybody sees
 * @property result the label of the result
 * @property name the label of the public name
 * @property anotherName the button that takes another name
 * @property country the label of the country
 * @property more the button that unfolds what else everybody sees
 * @property expanded how a screen reader hears that it is unfolded
 * @property collapsed how it hears that it is folded
 * @property searchCountry the label of the search field
 * @property noCountry what is shown when no country matches
 * @property alsoHeading the heading of what is sent besides
 * @property onePerList that a list keeps one result per player
 * @property privacy the link that opens the privacy policy
 * @property address the address of the privacy policy
 * @property publish the button that sends
 * @property close the button that closes and sends nothing
 */
public class PublishTexts(
  public val intro: String,
  public val shownHeading: String,
  public val result: String,
  public val name: String,
  public val anotherName: String,
  public val country: String,
  public val more: String,
  public val expanded: String,
  public val collapsed: String,
  public val searchCountry: String,
  public val noCountry: String,
  public val alsoHeading: String,
  public val onePerList: String,
  public val privacy: String,
  public val address: String,
  public val publish: String,
  public val close: String,
)
