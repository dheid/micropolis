package micropolisj.presentation.compose.report

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import java.util.Optional
import java.util.concurrent.CompletionStage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.report.ProblemDraft
import micropolisj.presentation.client.report.ProblemReport
import micropolisj.presentation.client.report.ReplyAddress
import micropolisj.presentation.client.report.ReportParcel
import micropolisj.presentation.compose.askThemed
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogHost
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.window.GameApplication

private val DIALOG_WIDTH = 640.dp

private const val SECURITY_POLICY = "https://github.com/dheid/micropolis/security/policy"
private const val PRIVACY = "https://micropolis.daniel-heid.de/privacy/"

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

/** The form and, once the player sends it, what becomes of the report. */
@Composable
private fun Report(
  report: ProblemReport,
  picture: ImageBitmap?,
  modifier: Modifier,
  onClose: () -> Unit,
) {
  var step by remember { mutableStateOf<ReportStep>(ReportStep.Writing) }
  // packs at once, because the city is read on this thread
  val start = { input: ReportInput, way: ReportWay ->
    val shown = picture?.takeIf { input.withPicture }
    val parcel =
      report.pack(
        draftOf(input),
        input.reply,
        Optional.ofNullable(shown?.let(::pngOf)),
        input.withCity,
      )
    step = sending(parcel, way, picture)
  }
  val close = DialogAction(guiText("report.close"), onClose)
  when (val current = step) {
    ReportStep.Writing ->
      ReportContent(
        reportTexts(),
        picture,
        preview = { previewOf(report, it) },
        acceptsReply = ReplyAddress::isAcceptable,
        onSend = { start(it, ReportWay.SERVER) },
        onForm = { start(it, ReportWay.FORM) },
        onCancel = onClose,
        modifier = modifier,
      )
    is ReportStep.Sending -> {
      ReportStatus(
        guiText(if (current.way == ReportWay.FORM) "report.opened" else "report.sending"),
        close,
        modifier,
      )
      // files, the network and the browser may take a while, so they stay off the UI thread
      LaunchedEffect(current) { step = withContext(Dispatchers.IO) { carryOut(report, current) } }
    }
    is ReportStep.Done ->
      if (current.sending.way == ReportWay.FORM) FormOpened(current, picture, close, modifier)
      else
        Answered(current, close, modifier) { way ->
          step = sending(current.sending.parcel, way, picture, current)
        }
  }
}

/** Sends the [parcel] next, again after [before]; the form needs the picture on the clipboard. */
private fun sending(
  parcel: ReportParcel,
  way: ReportWay,
  picture: ImageBitmap?,
  before: ReportStep.Done? = null,
): ReportStep {
  if (way == ReportWay.FORM && parcel.hasPicture()) {
    picture?.let(::copyPicture)
  }
  return ReportStep.Sending(parcel, way, before?.folder)
}

private fun carryOut(report: ProblemReport, sending: ReportStep.Sending): ReportStep {
  val parcel = sending.parcel
  // first, so that nothing the player wrote is lost if sending fails
  val folder = sending.folder ?: report.save(parcel).orElse(null)
  val taken =
    when (sending.way) {
      ReportWay.SERVER -> report.deliver(parcel)
      ReportWay.FORM -> report.openForm(parcel)
    }
  return ReportStep.Done(sending, folder, taken)
}

/** What the server answered; after a failure the player can send the report [again]. */
@Composable
private fun Answered(
  done: ReportStep.Done,
  close: DialogAction,
  modifier: Modifier,
  again: (ReportWay) -> Unit,
) {
  val message = guiText(if (done.taken) "report.sent" else "report.failed")
  val text = "$message\n\n${savedText(done)}"
  if (done.taken) {
    ReportStatus(text, close, modifier)
  } else {
    ReportStatus(
      text,
      DialogAction(guiText("report.retry")) { again(ReportWay.SERVER) },
      modifier,
      cancel = close,
      secondary = listOf(DialogAction(guiText("report.open")) { again(ReportWay.FORM) }),
    )
  }
}

/** What is left to do in the form of the browser, with its link. */
@Composable
private fun FormOpened(
  done: ReportStep.Done,
  picture: ImageBitmap?,
  close: DialogAction,
  modifier: Modifier,
) {
  val parcel = done.sending.parcel
  val address = parcel.formAddress().toString()
  val message =
    listOfNotNull(
      if (done.taken) guiText("report.opened") else null,
      if (parcel.hasPicture()) guiText("report.paste") else null,
      savedText(done),
      if (done.folder != null && parcel.hasCity()) guiText("report.attach") else null,
    )
  ReportStatus(
    message.joinToString("\n\n"),
    close,
    modifier,
    secondary =
      listOfNotNull(
        DialogAction(guiText("report.copy_link")) { copyText(address) },
        picture
          ?.takeIf { parcel.hasPicture() }
          ?.let { DialogAction(guiText("report.copy_picture")) { copyPicture(it) } },
      ),
    link = ReportLink(guiText(if (done.taken) "report.later" else "report.no_browser"), address),
  )
}

@Composable
private fun savedText(done: ReportStep.Done): String =
  if (done.folder == null) guiText("report.not_saved")
  else guiText("report.saved", done.folder.toString())

private fun draftOf(input: ReportInput) = ProblemDraft(input.happened, input.expected, input.steps)

private fun previewOf(report: ProblemReport, input: ReportInput): String {
  val text = report.prepare(draftOf(input)).text()
  return if (input.reply.isBlank()) text else "$text\nReply to\n${input.reply.trim()}\n"
}

@Composable
private fun reportTexts(): ReportTexts =
  ReportTexts(
    notice = guiText("report.notice", PRIVACY),
    happened = guiText("report.happened"),
    expected = guiText("report.expected"),
    steps = guiText("report.steps"),
    reply = guiText("report.reply"),
    replyInvalid = guiText("report.reply_invalid"),
    picture = guiText("report.picture"),
    pictureDescription = guiText("report.picture_of"),
    city = guiText("report.city"),
    preview = guiText("report.preview"),
    formNotice =
      guiText("report.github_public") + " " + guiText("report.security", SECURITY_POLICY),
    cancel = guiText("report.cancel"),
    form = guiText("report.open"),
    send = guiText("report.send"),
  )
