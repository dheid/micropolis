package micropolisj.presentation.compose.highscore

import micropolisj.presentation.compose.dialog.Fact

/**
 * The facts of the marked row of an online list.
 *
 * @property title whose run it is
 * @property about where the run comes from, a few words each
 * @property facts what is known about its city
 */
public class OnlineDetailsState(
  public val title: String,
  public val about: List<String>,
  public val facts: List<Fact>,
)
