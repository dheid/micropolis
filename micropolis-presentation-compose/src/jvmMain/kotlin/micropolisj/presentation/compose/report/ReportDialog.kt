package micropolisj.presentation.compose.report

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import java.util.Optional
import java.util.concurrent.CompletionStage
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.report.ProblemDraft
import micropolisj.presentation.client.report.ProblemReport
import micropolisj.presentation.client.report.SentReport
import micropolisj.presentation.compose.askThemed
import micropolisj.presentation.compose.dialog.DialogHost
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.window.GameApplication

private val DIALOG_WIDTH = 600.dp

private const val SECURITY_POLICY = "https://github.com/dheid/micropolis/security/policy"

/**
 * Takes a picture of the game window of [application] and shows the dialog that reports a problem,
 * in the colors of [theme] at the interface size [zoom]. Completes once the dialog is closed.
 */
public fun showProblemReport(
  application: GameApplication,
  theme: InterfaceTheme,
  zoom: Float,
  report: ProblemReport,
): CompletionStage<Unit> =
  application.picture().thenCompose { picture ->
    askProblemReport(application.dialogs, theme, zoom, report, picture)
  }

/** The dialog of [host] that reports a problem with [picture], none if null. */
internal fun askProblemReport(
  host: DialogHost,
  theme: InterfaceTheme,
  zoom: Float,
  report: ProblemReport,
  picture: ImageBitmap?,
): CompletionStage<Unit> =
  host.askThemed("report.title", theme, zoom, Unit) { answer ->
    Report(report, picture, Modifier.width(DIALOG_WIDTH)) { answer(Unit) }
  }

/** The form and, once it is sent, what became of the report. */
@Composable
private fun Report(
  report: ProblemReport,
  picture: ImageBitmap?,
  modifier: Modifier,
  onClose: () -> Unit,
) {
  var sent by remember { mutableStateOf<Pair<SentReport, ReportInput>?>(null) }
  val shown = sent
  if (shown == null) {
    ReportContent(
      reportTexts(),
      picture,
      preview = { happened, expected, steps ->
        report.prepare(ProblemDraft(happened, expected, steps)).text()
      },
      onSend = { input ->
        val png = picture?.takeIf { input.withPicture }
        png?.let(::copyPicture)
        val result =
          report.send(
            ProblemDraft(input.happened, input.expected, input.steps),
            Optional.ofNullable(png?.let(::pngOf)),
            input.withCity,
          )
        sent = result to input
      },
      onCancel = onClose,
      modifier = modifier,
    )
  } else {
    val (result, input) = shown
    SentContent(
      sentTexts(result, input),
      onCopyLink = { copyText(result.address.toString()) },
      onCopyPicture = picture?.takeIf { input.withPicture }?.let { { copyPicture(it) } },
      onClose = onClose,
      modifier = modifier,
    )
  }
}

@Composable
private fun reportTexts(): ReportTexts =
  ReportTexts(
    notice = guiText("report.public"),
    security = guiText("report.security", SECURITY_POLICY),
    happened = guiText("report.happened"),
    expected = guiText("report.expected"),
    steps = guiText("report.steps"),
    picture = guiText("report.picture"),
    pictureDescription = guiText("report.picture_of"),
    city = guiText("report.city"),
    preview = guiText("report.preview"),
    cancel = guiText("report.cancel"),
    open = guiText("report.open"),
  )

@Composable
private fun sentTexts(result: SentReport, input: ReportInput): SentTexts {
  val folder = result.folder.orElse(null)
  val message =
    listOfNotNull(
      if (result.browserOpened) guiText("report.opened") else null,
      if (input.withPicture) guiText("report.paste") else null,
      if (folder == null) guiText("report.not_saved")
      else guiText("report.saved", folder.toString()),
      if (folder != null && input.withCity) guiText("report.attach") else null,
    )
  return SentTexts(
    message = message.joinToString("\n\n"),
    linkLabel = guiText(if (result.browserOpened) "report.later" else "report.no_browser"),
    link = result.address.toString(),
    copyLink = guiText("report.copy_link"),
    copyPicture = guiText("report.copy_picture"),
    close = guiText("report.close"),
  )
}
