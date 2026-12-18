package micropolisj.presentation.compose.about

internal val SAMPLE_LINKS: List<AboutLinkItem> =
  listOf(
    AboutLinkItem("Website", "Website (Opens in Browser)", "https://example.org/site"),
    AboutLinkItem("Manual", "Manual (Opens in Browser)", "https://example.org/manual"),
    AboutLinkItem("Source", "Source (Opens in Browser)", "https://example.org/source"),
  )

internal val SAMPLE_TEXTS: AboutTexts =
  AboutTexts(
    title = "Micropolis",
    version = "Version 2.2.0 (Build abc1234)",
    copyright = "Copyright by somebody",
    copy = "Copy Version Info",
    copied = "Copied",
    close = "Close",
    infoTab = "Info",
    creditsTab = "Credits",
    licensesTab = "Licenses",
    info = listOf("Works offline.", "Can be enlarged."),
    links = SAMPLE_LINKS,
    credits = "Maintainer: Somebody\nTranslations：Others",
    trademark = "A trademark note.",
    licenseNotice = "Free software.\n\nWith a runtime.",
    licenses = (1..200).joinToString("\n") { "license line $it" } + "\nthe very last line",
    noBrowser = "No browser could be started. Copy this address:",
  )
