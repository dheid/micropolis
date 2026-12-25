package micropolisj.presentation.compose.publish

/**
 * Everything the dialog that publishes a result shows.
 *
 * @property texts its fixed texts
 * @property shown what everybody will see, label and value
 * @property alsoSent what is sent besides, label and value
 * @property countries the countries to choose from, "not stated" first
 * @property matching the countries whose name holds the searched text
 * @property country the code of the chosen one, empty for none
 * @property status what happened and what to do next, empty before anything did, where the intro
 *   stands
 * @property canPublish whether "Publish" can be pressed
 * @property editable whether name and country can still be changed
 */
public class PublishState(
  public val texts: PublishTexts,
  public val shown: List<PublishRow>,
  public val alsoSent: List<PublishRow>,
  public val countries: List<PublishCountry>,
  public val matching: (String) -> List<PublishCountry>,
  public val country: String,
  public val status: String,
  public val canPublish: Boolean,
  public val editable: Boolean,
)
