package micropolisj.presentation.compose.demand

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.view.DemandBrake
import micropolisj.presentation.compose.LocalGuiLocale

/** A modern city whose residents find too few jobs. */
internal fun jobless(): FixedDemand =
  FixedDemand(-500, 300, 0).apply { residentialBrake = DemandBrake.FEW_JOBS }

internal const val FEW_JOBS_LINE = "Residential: -5. Few jobs: zone commerce or industry."

/** The gauge of [model] in [locale]. */
@Composable
internal fun ShownGauge(
  model: FixedDemand,
  locale: Locale = Locale.ENGLISH,
  onClick: () -> Unit = {},
) {
  CompositionLocalProvider(LocalGuiLocale provides locale) {
    DemandGauge(
      ShownDemand(model, model) { model.isModern },
      DemandColors.forTheme(InterfaceTheme.LIGHT),
      onClick,
    )
  }
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.gauge(): SemanticsNodeInteraction =
  onNodeWithContentDescription("Demand for Zones", substring = true)

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.panel(): SemanticsNodeInteraction = onNodeWithTag("demand.explanation")
