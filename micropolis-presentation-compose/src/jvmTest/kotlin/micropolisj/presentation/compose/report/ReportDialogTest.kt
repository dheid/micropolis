package micropolisj.presentation.compose.report

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.compose.ui.unit.dp
import java.net.URI
import java.nio.file.Path
import java.time.InstantSource
import java.util.Locale
import java.util.concurrent.CopyOnWriteArrayList
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.report.Anonymizer
import micropolisj.presentation.client.report.ProblemReport
import micropolisj.presentation.client.report.ReportEnvironment
import micropolisj.presentation.client.report.ReportEvidence
import micropolisj.presentation.client.report.ReportParcel
import micropolisj.presentation.client.report.ReportStore
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.dialog.DialogHost
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** The whole way of a report through the dialog, with a server and a browser of the test. */
@OptIn(ExperimentalTestApi::class)
class ReportDialogTest {
  @TempDir private lateinit var home: Path
  private val host = DialogHost()
  private val delivered = CopyOnWriteArrayList<ReportParcel>()
  private val opened = CopyOnWriteArrayList<URI>()
  @Volatile private var serverAnswers = true

  private fun ComposeUiTest.show(locale: Locale = Locale.ENGLISH) {
    val report =
      ProblemReport(
        ReportEnvironment("1", "Linux", "English"),
        Anonymizer("", ""),
        ReportEvidence("", "", "", ""),
        { ByteArray(1) },
        ReportStore(home, InstantSource.system()),
        {
          delivered.add(it)
          serverAnswers
        },
        { opened.add(it) },
      )
    askProblemReport(host, InterfaceTheme.LIGHT, 1f, report, picture = null)
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides locale) {
        host.dialogs().forEach { it.Content() }
      }
    }
    onAllNodes(hasSetTextAction())[0].performTextInput("no power")
  }

  private fun ComposeUiTest.await(text: String) =
    waitUntilExactlyOneExists(hasText(text, substring = true), timeoutMillis = 10_000)

  @Test
  fun tellsThatTheReportWasSent() = runComposeUiTest {
    show()

    onNodeWithText("Send").performClick()

    await("Your report was sent.")
  }

  @Test
  fun hasRoomForTheSendButtonBesideLongLabels() = runComposeUiTest {
    show(Locale.GERMAN)

    onNodeWithText("Senden").assertWidthIsAtLeast(80.dp)
  }

  @Test
  fun sendsAgainAfterAFailure() = runComposeUiTest {
    serverAnswers = false
    show()
    onNodeWithText("Send").performClick()
    await("could not be sent")
    serverAnswers = true

    onNodeWithText("Try Again").performClick()
    await("Your report was sent.")

    assertThat(delivered).hasSize(2)
  }

  @Test
  fun savesAReportOnceThatIsSentTwice() = runComposeUiTest {
    serverAnswers = false
    show()
    onNodeWithText("Send").performClick()
    await("could not be sent")
    serverAnswers = true

    onNodeWithText("Try Again").performClick()
    await("Your report was sent.")

    assertThat(home.toFile().list()).hasSize(1)
  }

  @Test
  fun opensTheFormAfterAFailure() = runComposeUiTest {
    serverAnswers = false
    show()
    onNodeWithText("Send").performClick()
    await("could not be sent")

    onNodeWithText("Open GitHub Form").performClick()
    await("open this link later")

    assertThat(opened).hasSize(1)
  }

  @Test
  fun closesOnCancel() = runComposeUiTest {
    show()

    onNodeWithText("Cancel").performClick()

    assertThat(host.dialogs()).isEmpty()
  }
}
