package micropolisj.presentation.compose.about

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.net.URI
import java.util.concurrent.CompletionStage
import java.util.function.Predicate
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.text.AboutText
import micropolisj.presentation.client.text.LicenseText
import micropolisj.presentation.compose.askThemed
import micropolisj.presentation.compose.dialog.DialogHost
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.loadGameImage

private const val APP_ICON = "/micropolism-128.png"
// wide enough for the links of the first tab in two rows
private val DIALOG_WIDTH = 600.dp

/**
 * Shows the About dialog of [host] in the colors of [theme] at the interface size [zoom], closed by
 * Close and Escape: the [AboutContent] with the system clipboard as clipboard and [browser] to open
 * the links, which tells whether a browser started. Completes once the dialog is closed.
 */
public fun showAboutDialog(
  host: DialogHost,
  theme: InterfaceTheme,
  zoom: Float,
  browser: Predicate<URI>,
): CompletionStage<Unit> {
  val about = AboutText.current()
  return host.askThemed("main.about_caption", theme, zoom, Unit) { answer ->
    AboutContent(
      texts = aboutTexts(about),
      report = about.report(),
      onOpen = { browser.test(URI.create(it)) },
      onCopy = {
        Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(it), null)
      },
      onClose = { answer(Unit) },
      modifier = Modifier.width(DIALOG_WIDTH),
      icon = remember { loadGameImage(APP_ICON) },
    )
  }
}

@Composable
private fun aboutTexts(about: AboutText): AboutTexts =
  AboutTexts(
    title = guiText("PRODUCT"),
    version = about.versionLine(),
    copyright = guiText("about.copyright"),
    copy = guiText("about.copy"),
    copied = guiText("about.copied"),
    close = guiText("about.close"),
    infoTab = guiText("about.tab.info"),
    creditsTab = guiText("about.tab.credits"),
    licensesTab = guiText("about.tab.licenses"),
    info = listOf(guiText("about.privacy"), guiText("about.accessibility")),
    links =
      about.links.map {
        val label = guiText(it.labelKey())
        AboutLinkItem(label, guiText("about.opens_browser", label), it.address())
      },
    credits = guiText("about.credits"),
    trademark = guiText("about.trademark"),
    licenseNotice = guiText("about.license_notice"),
    licenses = remember { LicenseText.read() },
    noBrowser = guiText("about.no_browser"),
  )
