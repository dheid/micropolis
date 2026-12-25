package micropolisj.presentation.compose.evaluation

import java.util.concurrent.CompletionStage
import java.util.function.Consumer
import java.util.function.Supplier
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.evaluation.ChosenMeasures
import micropolisj.presentation.client.evaluation.MeasureSection
import micropolisj.presentation.client.evaluation.MeasuredCity
import micropolisj.presentation.compose.askThemed
import micropolisj.presentation.compose.dialog.DialogHost

/**
 * The player's choice of measures, which is the same for all cities, and the dialog that makes it.
 *
 * @param pause halts the simulation while the dialog it is given is open
 */
public class PlayerMeasures(
  private val chosen: ChosenMeasures,
  private val dialogs: DialogHost,
  private val pause: Consumer<Supplier<CompletionStage<Unit>>>,
) {
  /** The measures of a city, followed from now on. */
  internal fun of(city: MeasuredCity): MeasureSection = MeasureSection.forCity(chosen, city)

  /** Opens the dialog of the measures of [section] in the colors of [theme] at size [zoom]. */
  internal fun choose(section: MeasureSection, theme: InterfaceTheme, zoom: Float) {
    pause.accept {
      dialogs.askThemed("measures.title", theme, zoom, Unit) { answer ->
        MeasureChoiceContent(section) { answer(Unit) }
      }
    }
  }
}
