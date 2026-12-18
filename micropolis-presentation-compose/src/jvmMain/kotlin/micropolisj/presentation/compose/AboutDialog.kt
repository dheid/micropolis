package micropolisj.presentation.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.awt.Dialog
import java.awt.Toolkit
import java.awt.Window
import java.awt.datatransfer.StringSelection
import java.net.URI
import java.util.Locale
import java.util.function.Predicate
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.text.AboutText
import micropolisj.presentation.client.text.LicenseText

private const val APP_ICON = "/micropolism-128.png"
private const val DIALOG_WIDTH = 600
private const val DIALOG_HEIGHT = 580

/**
 * The modal About dialog of [owner] in the colors of [theme] at the interface size [zoom], closed
 * by Close and Escape: the [AboutContent] with the system clipboard as clipboard and [browser] to
 * open the links, which tells whether a browser started.
 */
public fun aboutDialog(
  owner: Window,
  theme: InterfaceTheme,
  zoom: Float,
  browser: Predicate<URI>,
): Dialog {
  val title = formatGuiText(Locale.getDefault(), "main.about_caption", emptyArray())
  val about = AboutText.current()
  return modalDialog(owner, title, scaledSize(DIALOG_WIDTH, DIALOG_HEIGHT, zoom)) { dialog ->
    InterfaceScale(zoom) {
      MicropolisTheme(theme) {
        AboutContent(
          texts = aboutTexts(about),
          report = about.report(),
          onOpen = { browser.test(URI.create(it)) },
          onCopy = {
            Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(it), null)
          },
          onClose = dialog::dispose,
          icon = remember { loadGameImage(APP_ICON) },
        )
      }
    }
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
    credits = guiText("about.credits") + "\n\n" + guiText("about.trademark"),
    licenses = guiText("about.license_notice") + "\n\n" + remember { LicenseText.read() },
    noBrowser = guiText("about.no_browser"),
  )
