package micropolisj.presentation.compose.report

/**
 * The texts of the form that reports a problem. [hint] shows in the empty field; [unfolded] and
 * [folded] tell the state of the part below [details].
 */
public class ReportTexts(
  public val happened: String,
  public val hint: String,
  public val reply: String,
  public val replyInvalid: String,
  public val picture: String,
  public val pictureDescription: String,
  public val city: String,
  public val details: String,
  public val unfolded: String,
  public val folded: String,
  public val notice: String,
  public val cancel: String,
  public val form: String,
  public val send: String,
)
