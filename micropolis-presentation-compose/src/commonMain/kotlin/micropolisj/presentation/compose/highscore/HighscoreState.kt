package micropolisj.presentation.compose.highscore

/**
 * Everything the list of highscores shows at one moment.
 *
 * @property texts the fixed texts
 * @property choices the choices above the list
 * @property rows the results, the best first
 * @property selected the index of the marked row
 * @property standing the sentences about the marked row
 * @property empty how a result gets into the list, while it has none
 * @property note why the city being played enters no list, if it does not
 * @property details the story of the marked row, while there is one
 * @property questionsAnswered how often the question whether to remove a result was answered
 * @property rules the rules of the highscores, which the link above the list unfolds
 */
public class HighscoreState(
  public val texts: HighscoreTexts,
  public val choices: List<HighscoreChoiceState>,
  public val rows: List<HighscoreRowState>,
  public val selected: Int,
  public val standing: List<String>,
  public val empty: String?,
  public val note: String?,
  public val details: HighscoreDetailsState?,
  public val questionsAnswered: Int,
  public val rules: HighscoreRulesState,
)
