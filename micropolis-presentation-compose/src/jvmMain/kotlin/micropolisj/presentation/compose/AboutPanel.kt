package micropolisj.presentation.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.awt.ComposePanel
import java.awt.Dialog
import java.awt.Dimension
import java.awt.Toolkit
import java.awt.Window
import java.awt.datatransfer.StringSelection
import java.net.URI
import java.util.Locale
import java.util.function.Consumer
import java.util.function.Predicate
import javax.swing.JDialog
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.text.AboutText
import micropolisj.presentation.client.text.LicenseText

private const val APP_ICON = "/micropolism-128.png"
private const val DIALOG_WIDTH = 600
private const val DIALOG_HEIGHT = 580
private const val SCREEN_SHARE = 0.9f

/**
 * The modal About dialog of [owner], closed by Close and Escape: the [aboutPanel] with the system
 * clipboard as clipboard and [browser] to open the links.
 */
public fun aboutDialog(
  owner: Window,
  theme: InterfaceTheme,
  zoom: Float,
  browser: Predicate<URI>,
): Dialog {
  val dialog = JDialog(owner)
  dialog.title = formatGuiText(Locale.getDefault(), "main.about_caption", emptyArray())
  dialog.isModal = true
  dialog.defaultCloseOperation = JDialog.DISPOSE_ON_CLOSE
  val clipboard =
    Consumer<String> {
      Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(it), null)
    }
  dialog.contentPane.add(
    aboutPanel(AboutText.current(), theme, zoom, browser, clipboard, dialog::dispose)
  )
  dialog.contentPane.preferredSize =
    Dimension((DIALOG_WIDTH * zoom).toInt(), (DIALOG_HEIGHT * zoom).toInt())
  dialog.pack()
  dialog.setLocationRelativeTo(owner)
  return dialog
}

/**
 * A Swing panel with the [AboutContent] in the colors of [theme] ([MicropolisTheme]), for the About
 * dialog. [browser] opens an address and tells whether a browser started, [clipboard] receives the
 * system information, [onClose] closes the dialog; [zoom] is the interface size (see
 * [InterfaceScale]).
 */
public fun aboutPanel(
  about: AboutText,
  theme: InterfaceTheme,
  zoom: Float,
  browser: Predicate<URI>,
  clipboard: Consumer<String>,
  onClose: Runnable,
): ComposePanel {
  val panel = ComposePanel()
  panel.setContent {
    InterfaceScale(zoom) {
      MicropolisTheme(theme) {
        AboutContent(
          texts = aboutTexts(about),
          report = about.report(),
          onOpen = { browser.test(URI.create(it)) },
          onCopy = { clipboard.accept(it) },
          onClose = { onClose.run() },
          icon = remember { loadGameImage(APP_ICON) },
        )
      }
    }
  }
  forwardShortcuts(panel)
  return panel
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
