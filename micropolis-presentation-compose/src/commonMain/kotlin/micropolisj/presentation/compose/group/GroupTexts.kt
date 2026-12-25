package micropolisj.presentation.compose.group

/**
 * The fixed texts of the dialog.
 *
 * @property intro what a group is and who sees its list
 * @property notes what is sent, what leaving does and how the group works without publishing
 * @property fold the button that unfolds the notes
 * @property expanded how a screen reader hears that they are unfolded
 * @property collapsed how it hears that they are folded
 * @property start the button that makes a group
 * @property enter the name of the field for the code of a group
 * @property join the button that joins it
 * @property code the heading of the code of the own group
 * @property copy the button that copies the code
 * @property copied that it was copied
 * @property leave the button that asks to leave
 * @property question what leaving means
 * @property confirm the button that leaves
 * @property stay the button that does not
 * @property close the button that closes the dialog
 */
public class GroupTexts(
  public val intro: String,
  public val notes: List<String>,
  public val fold: String,
  public val expanded: String,
  public val collapsed: String,
  public val start: String,
  public val enter: String,
  public val join: String,
  public val code: String,
  public val copy: String,
  public val copied: String,
  public val leave: String,
  public val question: String,
  public val confirm: String,
  public val stay: String,
  public val close: String,
)
