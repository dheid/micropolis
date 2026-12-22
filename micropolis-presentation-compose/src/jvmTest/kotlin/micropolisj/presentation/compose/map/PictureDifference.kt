package micropolisj.presentation.compose.map

import kotlin.math.abs

/** The largest difference of a channel between two pictures of the same size. */
internal fun largestDifference(first: IntArray, second: IntArray): Int =
  first.indices.maxOf { at ->
    (0 until Int.SIZE_BITS step Byte.SIZE_BITS).maxOf { shift ->
      abs((first[at] ushr shift and 0xFF) - (second[at] ushr shift and 0xFF))
    }
  }
