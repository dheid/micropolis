package micropolisj.presentation.compose.highscore

/**
 * Everything the view of the online lists shows at one moment.
 *
 * @property invitation what is loaded and what is sent, while the player does not allow loading
 *   them; nothing else is shown then
 * @property choices the choices above the list
 * @property country the choice of a country, while the list of a country is chosen
 * @property aidsNote why the list is not that of the results with aids
 * @property summary where the own result stands, or how many entries there are
 * @property status how old the list is, and why it is missing or old
 * @property texts the fixed texts of the list
 * @property rows the rows of the list
 * @property selected the index of the marked row
 * @property details the facts of the marked row, while there are rows
 */
public class OnlineListsState(
  public val invitation: String?,
  public val choices: List<HighscoreChoiceState>,
  public val country: OnlineCountryState?,
  public val aidsNote: String?,
  public val summary: List<String>,
  public val status: List<String>,
  public val texts: HighscoreTexts,
  public val rows: List<HighscoreRowState>,
  public val selected: Int,
  public val details: OnlineDetailsState?,
)
