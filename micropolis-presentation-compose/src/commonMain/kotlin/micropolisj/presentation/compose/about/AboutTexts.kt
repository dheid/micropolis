package micropolisj.presentation.compose.about

/**
 * A link of the About dialog: its [label], the [description] screen readers say, and its [address].
 */
public class AboutLinkItem(
  public val label: String,
  public val description: String,
  public val address: String,
)

/** The texts [AboutContent] shows, already localized; the caller reads them from the bundles. */
public class AboutTexts(
  public val title: String,
  public val version: String,
  public val copyright: String,
  public val copy: String,
  public val copied: String,
  public val close: String,
  public val infoTab: String,
  public val creditsTab: String,
  public val licensesTab: String,
  public val info: List<String>,
  public val links: List<AboutLinkItem>,
  public val credits: String,
  public val trademark: String,
  public val licenseNotice: String,
  public val licenses: String,
  public val noBrowser: String,
)
