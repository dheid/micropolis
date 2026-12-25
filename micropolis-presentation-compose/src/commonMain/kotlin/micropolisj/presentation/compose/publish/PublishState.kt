package micropolisj.presentation.compose.publish

import micropolisj.presentation.compose.dialog.Fact

/**
 * Everything the dialog that publishes a result shows.
 *
 * @property texts its fixed texts
 * @property value the points or the time of the result
 * @property board the list it goes into, in a few words
 * @property name the public name
 * @property more what else everybody will see
 * @property alsoSent what is sent besides, one sentence each
 * @property countries the countries to choose from, "not stated" first
 * @property matching the countries whose name holds the searched text
 * @property country the code of the chosen one, empty for none
 * @property status what happened and what to do next, empty before anything did, where the intro
 *   stands
 * @property canPublish whether "Publish" can be pressed, and name and country can still be changed
 * @property settled whether nothing is left to decide, so that only the status is shown
 */
public class PublishState(
  public val texts: PublishTexts,
  public val value: String,
  public val board: List<String>,
  public val name: String,
  public val more: List<Fact>,
  public val alsoSent: List<String>,
  public val countries: List<PublishCountry>,
  public val matching: (String) -> List<PublishCountry>,
  public val country: String,
  public val status: String,
  public val canPublish: Boolean,
  public val settled: Boolean,
)
