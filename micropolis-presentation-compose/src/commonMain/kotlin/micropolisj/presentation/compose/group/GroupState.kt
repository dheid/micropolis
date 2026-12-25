package micropolisj.presentation.compose.group

/**
 * Everything the dialog of the group of friends shows.
 *
 * @property texts its fixed texts
 * @property code the code of the group of the player, `null` while they are in none
 * @property problem why the last text was not taken as a code
 * @property leaving whether the player is asked if they want to leave the group
 */
public class GroupState(
  public val texts: GroupTexts,
  public val code: String?,
  public val problem: String?,
  public val leaving: Boolean,
)
