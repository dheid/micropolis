package micropolisj.presentation.compose.budget

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.theme.MicropolisTheme

/**
 * The color of an amount of this tone in [scheme]: gains in `tertiary`, losses in `error`, balances
 * in the text color. The sign of the amount tells the same, for those who do not see the color.
 */
internal fun AmountTone.color(scheme: ColorScheme): Color =
  when (this) {
    AmountTone.NEUTRAL -> scheme.onSurface
    AmountTone.GAIN -> scheme.tertiary
    AmountTone.LOSS -> scheme.error
  }

/**
 * The cash flow as a table: a row of headers, then one row per name of [balance] with an amount per
 * year, right-aligned; the last row, the closing cash, is bold and stands on a band of its own.
 */
@Composable
internal fun CashFlowTable(balance: BalanceItems) {
  val years = balance.years
  Column(
    Modifier.fillMaxWidth().semantics {
      collectionInfo =
        CollectionInfo(rowCount = balance.rows.size + 1, columnCount = years.size + 1)
    }
  ) {
    Row {
      ColumnHeader(balance.title, Modifier.weight(1f).cell(0, 0), TextAlign.Start)
      years.forEachIndexed { index, year ->
        ColumnHeader(year.header, Modifier.width(AMOUNT_WIDTH).cell(0, index + 1))
      }
    }
    balance.rows.forEachIndexed { row, name ->
      val closing = row == balance.rows.lastIndex
      val weight = if (closing) FontWeight.Bold else FontWeight.Normal
      val band =
        if (closing) Modifier.band(MaterialTheme.colorScheme.surfaceContainer) else Modifier
      Row(band.padding(vertical = MicropolisTheme.spacing.xs / 2)) {
        Text(name, Modifier.weight(1f).cell(row + 1, 0), fontWeight = weight)
        years.forEachIndexed { index, year ->
          val amount = year.cells[row]
          Text(
            amount.text,
            Modifier.width(AMOUNT_WIDTH).cell(row + 1, index + 1),
            color = amount.tone.color(MaterialTheme.colorScheme),
            textAlign = TextAlign.End,
            fontWeight = weight,
            style = MicropolisTheme.type.value,
          )
        }
      }
    }
  }
}

// the band reaches a little beyond the columns, so that the numbers stay in line with those above
private val BAND_OVERHANG = 8.dp

/** A band in [color] behind the row, the total stands on, wider than the row by its overhang. */
private fun Modifier.band(color: Color): Modifier = drawBehind {
  val overhang = BAND_OVERHANG.toPx()
  drawRoundRect(
    color,
    topLeft = Offset(-overhang, 0f),
    size = Size(size.width + 2 * overhang, size.height),
    cornerRadius = CornerRadius(overhang),
  )
}

private fun Modifier.cell(row: Int, column: Int): Modifier = semantics {
  collectionItemInfo = CollectionItemInfo(row, 1, column, 1)
}
