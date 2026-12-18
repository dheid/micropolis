package micropolisj.presentation.compose.dialog

import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.getOrNull

// pixels: two lines of text at twice the interface size
private const val MINIMUM_VIEWPORT = 96f

/**
 * The names of the parts below this root that the player cannot see: squeezed to nothing, or cut
 * off where no scrolling brings them into view.
 */
internal fun SemanticsNode.lostParts(): List<String> =
  descendants().filter { it.name().isNotEmpty() && it.isLost(size.width) }.map { it.name() }

private fun SemanticsNode.descendants(): List<SemanticsNode> =
  listOf(this) + children.flatMap { it.descendants() }

private fun SemanticsNode.isLost(rootWidth: Int): Boolean {
  val shown = boundsInRoot
  val squeezed = size.width == 0 || size.height == 0
  val outside = positionInRoot.x < 0 || positionInRoot.x + size.width > rootWidth
  // a part scrolled out of view has no bounds at all, which says nothing about its width
  val clipped = shown.height > 0 && shown.width < size.width
  val cutAcross = (outside || clipped) && !scrolls(SemanticsProperties.HorizontalScrollAxisRange)
  val cutDown = shown.height < size.height && !scrolls(SemanticsProperties.VerticalScrollAxisRange)
  return squeezed || cutAcross || cutDown
}

/** Whether a container around this node scrolls along [axis] and is itself large enough to use. */
private fun SemanticsNode.scrolls(axis: SemanticsPropertyKey<*>): Boolean =
  generateSequence(parent) { it.parent }
    .any { it.config.contains(axis) && it.boundsInRoot.height >= MINIMUM_VIEWPORT }

private fun SemanticsNode.name(): String =
  config.getOrNull(SemanticsProperties.Text)?.joinToString()
    ?: config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString()
    ?: ""
