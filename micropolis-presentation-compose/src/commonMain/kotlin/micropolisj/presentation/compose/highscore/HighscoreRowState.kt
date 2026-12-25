package micropolisj.presentation.compose.highscore

/**
 * A result of the list.
 *
 * @property rank its place
 * @property value its points or time
 * @property city the name of the city
 * @property date the day it was reached
 * @property thisCity whether the city being played reached it
 * @property spoken the row as one sentence for a screen reader
 * @property online what the online list says about it in a few words, empty for nothing
 * @property gap whether rows are left out here; such a row has only [spoken] and cannot be marked
 */
public class HighscoreRowState(
  public val rank: String,
  public val value: String,
  public val city: String,
  public val date: String,
  public val thisCity: Boolean,
  public val spoken: String,
  public val online: String = "",
  public val gap: Boolean = false,
)
