package micropolisj.presentation.compose.evaluation

import java.util.concurrent.CompletionStage
import java.util.function.Supplier
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.dialog.DialogHost
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class PlayerMeasuresTest {
  private val harness = MeasuresHarness()
  private val host = DialogHost()
  private val halting = mutableListOf<CompletionStage<Unit>>()
  private val measures =
    PlayerMeasures(harness.chosen, host) { question: Supplier<CompletionStage<Unit>> ->
      halting.add(question.get())
    }

  @Test
  fun opensTheDialogOfTheChoice() {
    measures.choose(harness.section, InterfaceTheme.LIGHT, 1f)

    assertThat(host.dialogs()).hasSize(1)
  }

  @Test
  fun haltsTheSimulationUntilTheDialogCloses() {
    measures.choose(harness.section, InterfaceTheme.LIGHT, 1f)

    assertThat(halting).hasSize(1)
  }
}
