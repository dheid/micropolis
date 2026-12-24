package micropolisj.presentation.compose.photo

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import java.util.Locale

/** The colors of the band, the same in every theme, because the picture is shared. */
internal val CAPTION_PAPER = Color(0xFFF4F1E8)

internal val CAPTION_INK = Color(0xFF22262B)

// sizes at the classic tile size; all of them grow with the scale of the picture
private const val TEXT_SIZE = 18
private const val SIDE_MARGIN = 12
private const val PADDING = 8

/** In a narrow picture the margin is this part of the width at most. */
private const val NARROW_MARGIN_PART = 16

/** A text made smaller stays this much inside its room, so that rounding never breaks a word. */
private const val FIT_SLACK = 0.98f

/** The lines of a caption and the room around them, in pixels of the picture. */
internal class CaptionLayout(
  val text: TextLayoutResult,
  val margin: Int,
  val padding: Int,
  val factor: Int,
) {
  /** The height of the band that holds the caption. */
  val height: Int
    get() = text.size.height + 2 * padding
}

/**
 * How [caption] lies in a band [width] pixels wide of a picture at [factor] times the classic tile
 * size: wrapped into as many lines as it needs, and smaller if a word is wider than the picture.
 */
internal fun captionLayout(caption: String, width: Int, factor: Int): CaptionLayout {
  val margin = minOf(SIDE_MARGIN * factor, width / NARROW_MARGIN_PART)
  val room = width - 2 * margin
  val measurer =
    TextMeasurer(
      createFontFamilyResolver(),
      // the shapes of Han characters follow the language
      LocaleList(Locale.getDefault().toLanguageTag()),
      Density(factor.toFloat()),
      LayoutDirection.Ltr,
    )
  val style =
    TextStyle(CAPTION_INK, TEXT_SIZE.sp, lineHeight = 1.5.em, textAlign = TextAlign.Center)
  val widest = measurer.measure(caption, style).multiParagraph.intrinsics.minIntrinsicWidth
  val fitted =
    if (widest > room) style.copy(fontSize = style.fontSize * (room / widest * FIT_SLACK))
    else style
  val text = measurer.measure(caption, fitted, constraints = Constraints.fixedWidth(room))
  return CaptionLayout(text, margin, PADDING * factor, factor)
}
