package micropolisj.presentation.compose.effect

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.flow.collectLatest

/**
 * Keeps the mood of [grade] on its target: slowly, one frame at a time, while [isGradual], and at
 * once otherwise (reduced motion, a paused game, a hidden window, no effect), so that nothing asks
 * for a frame then.
 */
@Composable
internal fun ColorGradeLoop(grade: ColorGradeEffect, isGradual: Boolean) {
  LaunchedEffect(grade, isGradual) {
    snapshotFlow { grade.target }
      .collectLatest { target ->
        if (isGradual) easeMood(grade, target) { withFrameNanos { it } } else grade.mood = target
      }
  }
}
