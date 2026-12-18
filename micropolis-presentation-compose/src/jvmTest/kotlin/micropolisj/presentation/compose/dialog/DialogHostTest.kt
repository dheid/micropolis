package micropolisj.presentation.compose.dialog

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class DialogHostTest {
  private val host = DialogHost()

  private fun ask() = host.ask("title", DialogSize(100, 50), closed = 0) { _ -> }

  @Test
  fun `an asked question is open`() {
    ask()

    assertThat(host.open).hasSize(1)
  }

  @Test
  fun `the question waits for its answer`() {
    assertThat(ask()).isNotDone()
  }

  @Test
  fun `closing the window answers with the closed value`() {
    val answer = ask()

    host.open.single().closeRequested()

    assertThat(answer).isCompletedWithValue(0)
  }

  @Test
  fun `an answered question is no longer open`() {
    ask()

    host.open.single().closeRequested()

    assertThat(host.open).isEmpty()
  }

  @Test
  fun `an opened dialog can be answered by others`() {
    val dialog = host.open("title", DialogSize(1, 1), closing = {}) { _: (Int) -> Unit -> }

    dialog.answer(2)

    assertThat(dialog.answered).isCompletedWithValue(2)
  }

  @Test
  fun `only the first answer counts`() {
    val dialog = host.open("title", DialogSize(1, 1), closing = {}) { _: (Int) -> Unit -> }
    dialog.answer(2)

    dialog.answer(3)

    assertThat(dialog.answered).isCompletedWithValue(2)
  }

  @Test
  fun `the closing of a dialog can do something else than answer`() {
    var asked = false
    host.open("title", DialogSize(1, 1), closing = { asked = true }) { _: (Int) -> Unit -> }

    host.open.single().closeRequested()

    assertThat(asked).isTrue()
  }
}
