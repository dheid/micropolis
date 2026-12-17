package micropolisj.presentation.compose.budget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private val GAP = 8.dp
private val SMALL_GAP = 4.dp
private val NAME_WIDTH = 140.dp
private val AMOUNT_WIDTH = 96.dp
private val VALUE_WIDTH = 48.dp
private const val MAX_TAX_RATE = 20
private const val MAX_PERCENT = 100
private const val NO_STEPS = 0

/**
 * The budget form: the tax rate, the funding of the services, the balance table and the options.
 * Changes of the rates reach [onTaxRate] and [onFund] (index in [funds], whole percent) at once;
 * [onApply] continues with the options as they are, [onCancel] takes the changes back (Escape).
 * Enter applies unless a control uses it.
 */
@Composable
public fun BudgetContent(
  texts: BudgetTexts,
  taxRate: Int,
  taxRevenue: String,
  onTaxRate: (Int) -> Unit,
  funds: List<FundItem>,
  onFund: (Int, Int) -> Unit,
  balance: List<BalanceColumnItem>,
  autoBudget: Boolean,
  onAutoBudget: (Boolean) -> Unit,
  paused: Boolean,
  onPaused: (Boolean) -> Unit,
  onReset: () -> Unit,
  onApply: () -> Unit,
  onCancel: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val focus = remember { FocusRequester() }
  LaunchedEffect(Unit) { focus.requestFocus() }
  Column(
    modifier
      .onPreviewKeyEvent { event ->
        val escape = event.type == KeyEventType.KeyUp && event.key == Key.Escape
        if (escape) onCancel()
        escape
      }
      .onKeyEvent { event ->
        val enter = event.type == KeyEventType.KeyUp && event.key == Key.Enter
        if (enter) onApply()
        enter
      }
      .padding(GAP),
    verticalArrangement = Arrangement.spacedBy(GAP),
  ) {
    TaxRow(texts, taxRate, taxRevenue, onTaxRate)
    HorizontalDivider()
    FundingRows(texts, funds, onFund)
    HorizontalDivider()
    BalanceTableContent(balance)
    HorizontalDivider()
    Options(texts, autoBudget, onAutoBudget, paused, onPaused)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(GAP, Alignment.End)) {
      OutlinedButton(onClick = onReset) { Text(texts.reset) }
      Button(onClick = onApply, modifier = Modifier.focusRequester(focus)) { Text(texts.apply) }
    }
  }
}

@Composable
private fun TaxRow(texts: BudgetTexts, taxRate: Int, taxRevenue: String, onTaxRate: (Int) -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(SMALL_GAP)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Spacer(Modifier.width(NAME_WIDTH))
      Header(texts.taxRateHeader, Modifier.weight(1f))
      Header(texts.annualReceiptsHeader, Modifier.width(AMOUNT_WIDTH + VALUE_WIDTH), TextAlign.End)
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(texts.taxRevenue, Modifier.width(NAME_WIDTH))
      Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
        PercentSlider(texts.taxRateHeader, taxRate, MAX_TAX_RATE, MAX_TAX_RATE - 1, onTaxRate)
      }
      Amount(taxRevenue, Modifier.width(AMOUNT_WIDTH + VALUE_WIDTH))
    }
  }
}

@Composable
private fun FundingRows(texts: BudgetTexts, funds: List<FundItem>, onFund: (Int, Int) -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(SMALL_GAP)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Spacer(Modifier.width(NAME_WIDTH))
      Header(texts.fundingLevelHeader, Modifier.weight(1f))
      Header(texts.requestedHeader, Modifier.width(AMOUNT_WIDTH), TextAlign.End)
      Header(texts.allocationHeader, Modifier.width(AMOUNT_WIDTH), TextAlign.End)
    }
    funds.forEachIndexed { index, fund ->
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(fund.label, Modifier.width(NAME_WIDTH))
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
          PercentSlider(fund.label, fund.percent, MAX_PERCENT, NO_STEPS) { onFund(index, it) }
        }
        Amount(fund.request, Modifier.width(AMOUNT_WIDTH))
        Amount(fund.allocation, Modifier.width(AMOUNT_WIDTH))
      }
    }
  }
}

@Composable
private fun Header(text: String, modifier: Modifier, align: TextAlign = TextAlign.Start) {
  Text(
    text,
    modifier.semantics { heading() },
    textAlign = align,
    style = MaterialTheme.typography.titleSmall,
  )
}

@Composable
private fun Amount(text: String, modifier: Modifier) {
  Text(text, modifier, textAlign = TextAlign.End)
}

/**
 * A slider in whole units from 0 to [max] with its value as text; [steps] discrete positions
 * between the ends (0: all values).
 */
@Composable
private fun RowScope.PercentSlider(
  name: String,
  value: Int,
  max: Int,
  steps: Int,
  onChange: (Int) -> Unit,
) {
  val state = remember(max, steps) { SliderState(0f, steps, trackRange = 0f..max.toFloat()) }
  // the form owns the value: the slider only reports where the player moved it
  SideEffect { state.value = value.toFloat() }
  Slider(
    state = state,
    onValueChange = { onChange(it.roundToInt()) },
    modifier =
      Modifier.weight(1f).semantics {
        contentDescription = name
        stateDescription = "$value%"
      },
  )
  Text("$value%", Modifier.width(VALUE_WIDTH), textAlign = TextAlign.End)
}

@Composable
private fun BalanceTableContent(columns: List<BalanceColumnItem>) {
  val rows = columns.firstOrNull()?.cells?.size ?: 0
  Row(
    Modifier.fillMaxWidth().padding(horizontal = GAP * 3).semantics {
      collectionInfo = CollectionInfo(rowCount = rows + 1, columnCount = columns.size)
    },
    horizontalArrangement = Arrangement.spacedBy(GAP),
  ) {
    columns.forEachIndexed { columnIndex, column ->
      val align = if (columnIndex == 0) TextAlign.Start else TextAlign.End
      Column(Modifier.weight(if (columnIndex == 0) 2f else 1f)) {
        Text(
          column.header,
          Modifier.fillMaxWidth().semantics {
            heading()
            collectionItemInfo = CollectionItemInfo(0, 1, columnIndex, 1)
          },
          textAlign = align,
          fontWeight = FontWeight.Bold,
        )
        column.cells.forEachIndexed { row, cell ->
          Text(
            cell,
            Modifier.fillMaxWidth().semantics {
              collectionItemInfo = CollectionItemInfo(row + 1, 1, columnIndex, 1)
            },
            textAlign = align,
          )
        }
      }
    }
  }
}

@Composable
private fun Options(
  texts: BudgetTexts,
  autoBudget: Boolean,
  onAutoBudget: (Boolean) -> Unit,
  paused: Boolean,
  onPaused: (Boolean) -> Unit,
) {
  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(GAP)) {
    CheckOption(texts.autoBudget, autoBudget, onAutoBudget, Modifier.weight(1f))
    CheckOption(texts.pauseGame, paused, onPaused, Modifier.weight(1f))
  }
}

@Composable
private fun CheckOption(
  label: String,
  checked: Boolean,
  onChange: (Boolean) -> Unit,
  modifier: Modifier,
) {
  Row(
    modifier.toggleable(value = checked, role = Role.Checkbox, onValueChange = onChange),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Checkbox(checked, null)
    Text(label)
  }
}
