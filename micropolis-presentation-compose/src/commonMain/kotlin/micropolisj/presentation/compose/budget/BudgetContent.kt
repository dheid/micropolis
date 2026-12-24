package micropolisj.presentation.compose.budget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.focus.buttonFocusRing
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.slider.ValueSlider
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.sound.toggling
import micropolisj.presentation.compose.theme.MicropolisTheme

internal val NAME_WIDTH = 168.dp
internal val AMOUNT_WIDTH = 104.dp
internal val LEVEL_WIDTH = 72.dp
private const val MAX_TAX_RATE = 20
private const val MAX_PERCENT = 100
private const val NO_STEPS = 0

/**
 * The budget form in three sections: the tax rate with the receipts it brings, the funding of the
 * services and the cash flow of the expected and the last years. Changes of the rates reach
 * [onTaxRate] and [onFund] (index in [funds], whole percent) at once; the options stand at the
 * start of the footer. The [loan] section stands after the funding while there is one, and its
 * buttons call [onBorrow] and [onRepay]. [taxGrowth] says below the tax rate how it moves the
 * growth of the city, while there is something to say. [onApply] continues with the options as they
 * are, [onCancel] takes the changes back (Escape). Enter applies unless a control uses it.
 */
@Composable
public fun BudgetContent(
  texts: BudgetTexts,
  taxRate: Int,
  taxRevenue: String,
  onTaxRate: (Int) -> Unit,
  funds: List<FundItem>,
  onFund: (Int, Int) -> Unit,
  balance: BalanceItems,
  autoBudget: Boolean,
  onAutoBudget: (Boolean) -> Unit,
  paused: Boolean,
  onPaused: (Boolean) -> Unit,
  onReset: () -> Unit,
  onApply: () -> Unit,
  onCancel: () -> Unit,
  modifier: Modifier = Modifier,
  loan: LoanItems? = null,
  onBorrow: () -> Unit = {},
  onRepay: () -> Unit = {},
  taxGrowth: String? = null,
) {
  DialogButtons(
    primary = DialogAction(texts.apply, onApply),
    modifier = modifier,
    cancel = DialogAction(texts.cancel, onCancel),
    secondary = listOf(DialogAction(texts.reset, onReset)),
    // the sections stand apart by room alone, the same between all of them
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.l),
    footerStart = {
      CheckOption(texts.autoBudget, autoBudget, onAutoBudget)
      CheckOption(texts.pauseGame, paused, onPaused)
    },
  ) {
    TaxSection(texts, taxRate, taxRevenue, taxGrowth, onTaxRate)
    FundingSection(texts, funds, onFund)
    if (loan != null) LoanSection(loan, onBorrow, onRepay)
    CashFlowSection(texts.cashFlowSection, balance)
  }
}

@Composable
private fun TaxSection(
  texts: BudgetTexts,
  taxRate: Int,
  taxRevenue: String,
  taxGrowth: String?,
  onTaxRate: (Int) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs)) {
    SectionHeader(texts.taxesSection)
    // the columns of the funding table, so that the rates and the amounts line up below each other
    Row(verticalAlignment = Alignment.CenterVertically) {
      Spacer(Modifier.weight(1f))
      ColumnHeader(texts.levelHeader, Modifier.width(LEVEL_WIDTH))
      ColumnHeader(texts.annualReceiptsHeader, Modifier.width(AMOUNT_WIDTH * 2))
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(texts.taxRateHeader, Modifier.width(NAME_WIDTH))
      LevelSlider(texts.taxRateHeader, taxRate, MAX_TAX_RATE, MAX_TAX_RATE - 1, onTaxRate)
      Amount("$taxRate%", Modifier.width(LEVEL_WIDTH))
      Amount(taxRevenue, Modifier.width(AMOUNT_WIDTH * 2))
    }
    // a screen reader reads the new sentence while the slider keeps the focus
    if (taxGrowth != null) {
      Text(taxGrowth, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
    }
  }
}

@Composable
private fun FundingSection(texts: BudgetTexts, funds: List<FundItem>, onFund: (Int, Int) -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs)) {
    SectionHeader(texts.fundingSection)
    Row(verticalAlignment = Alignment.CenterVertically) {
      ColumnHeader(texts.departmentHeader, Modifier.width(NAME_WIDTH), TextAlign.Start)
      Spacer(Modifier.weight(1f))
      ColumnHeader(texts.levelHeader, Modifier.width(LEVEL_WIDTH))
      ColumnHeader(texts.requestedHeader, Modifier.width(AMOUNT_WIDTH))
      ColumnHeader(texts.allocationHeader, Modifier.width(AMOUNT_WIDTH))
    }
    funds.forEachIndexed { index, fund ->
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(fund.label, Modifier.width(NAME_WIDTH))
        LevelSlider(fund.label, fund.percent, MAX_PERCENT, NO_STEPS) { onFund(index, it) }
        Amount("${fund.percent}%", Modifier.width(LEVEL_WIDTH))
        Amount(fund.request, Modifier.width(AMOUNT_WIDTH))
        Amount(fund.allocation, Modifier.width(AMOUNT_WIDTH))
      }
    }
  }
}

@Composable
private fun LoanSection(loan: LoanItems, onBorrow: () -> Unit, onRepay: () -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs)) {
    SectionHeader(loan.title)
    loan.lines.forEach { line ->
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(line.label, Modifier.weight(1f))
        Amount(line.value, Modifier.width(AMOUNT_WIDTH))
      }
    }
    // the rings of the buttons need room, which the space above and below them gives
    Row(
      Modifier.padding(top = MicropolisTheme.spacing.s),
      horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m),
    ) {
      LoanButton(loan.borrow, loan.canBorrow, onBorrow)
      LoanButton(loan.repay, loan.canRepay, onRepay)
    }
  }
}

/**
 * An outlined button as the secondary ones of the footer, in the full text color, because the muted
 * one made it look disabled; a disabled one is dimmed by Material and is no target of the pointer
 * or of the keyboard.
 */
@Composable
private fun LoanButton(text: String, enabled: Boolean, onClick: () -> Unit) {
  OutlinedButton(
    clicking(onClick),
    Modifier.buttonFocusRing(),
    enabled = enabled,
    shape = MicropolisTheme.shapes.button,
    colors =
      ButtonDefaults.outlinedButtonColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        contentColor = MaterialTheme.colorScheme.onSurface,
      ),
  ) {
    Text(text)
  }
}

@Composable
private fun CashFlowSection(title: String, balance: BalanceItems) {
  Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs)) {
    SectionHeader(title)
    CashFlowTable(balance)
  }
}

@Composable
private fun SectionHeader(text: String) {
  Text(text, Modifier.semantics { heading() }, style = MicropolisTheme.type.section)
}

/** The header of a column, muted and aligned like the column ([align], numbers at the end). */
@Composable
internal fun ColumnHeader(text: String, modifier: Modifier, align: TextAlign = TextAlign.End) {
  Text(
    text,
    modifier.semantics { heading() },
    textAlign = align,
    style = MicropolisTheme.type.caption,
    maxLines = 1,
  )
}

@Composable
private fun Amount(text: String, modifier: Modifier) {
  Text(text, modifier, textAlign = TextAlign.End, style = MicropolisTheme.type.value)
}

@Composable
private fun RowScope.LevelSlider(
  name: String,
  value: Int,
  max: Int,
  steps: Int,
  onChange: (Int) -> Unit,
) {
  ValueSlider(name, value, 0..max, "$value%", steps, onChange, Modifier.weight(1f))
}

@Composable
private fun CheckOption(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
  Row(
    Modifier.focusRing()
      .toggleable(value = checked, role = Role.Checkbox, onValueChange = toggling(onChange)),
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Checkbox(checked, null)
    Text(label)
  }
}
