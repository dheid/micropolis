package micropolisj.presentation.compose.evaluation

import micropolisj.presentation.client.evaluation.MeasureSection

/** The measures of the shown city, and what opens the dialog that chooses them. */
internal class ShownMeasures(val section: MeasureSection, val choose: () -> Unit)
