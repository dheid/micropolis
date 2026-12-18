package micropolisj.presentation.compose.budget

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import micropolisj.presentation.client.budget.BalanceTable
import micropolisj.presentation.client.budget.BudgetModel
import micropolisj.presentation.client.budget.BudgetOptionsModel
import micropolisj.presentation.compose.guiText

private const val ROADS = 0
private const val POLICE = 1

/**
 * The budget form on the [model] of the city: the rates take effect in the city at once, Escape and
 * [onClose] after a cancel take them back, Apply gives the options to [options]. [balance] is the
 * table of the last years, which a budget form does not change.
 */
@Composable
internal fun BudgetScreen(
  model: BudgetModel,
  options: BudgetOptionsModel,
  balance: BalanceTable,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  // the model is no observable: every change that the form makes shows its new numbers
  var revision by remember(model) { mutableIntStateOf(0) }
  var autoBudget by remember(options) { mutableStateOf(options.isAutoBudget) }
  var paused by remember(options) { mutableStateOf(options.isPaused) }
  val texts = budgetTexts()
  val roads = guiText("budgetdlg.road_fund")
  val police = guiText("budgetdlg.police_fund")
  val fire = guiText("budgetdlg.fire_fund")
  val funds = remember(model, revision) { fundItems(model, roads, police, fire) }
  BudgetContent(
    texts = texts,
    taxRate = model.taxRate,
    taxRevenue = model.taxRevenueText,
    onTaxRate = {
      model.chooseTaxRate(it)
      revision++
    },
    funds = funds,
    onFund = { index, percent ->
      when (index) {
        ROADS -> model.fundRoads(percent)
        POLICE -> model.fundPoliceStations(percent)
        else -> model.fundFireStations(percent)
      }
      revision++
    },
    balance = balance.columns().map { BalanceColumnItem(it.header(), it.cells()) },
    autoBudget = autoBudget,
    onAutoBudget = { autoBudget = it },
    paused = paused,
    onPaused = { paused = it },
    onReset = {
      model.reset()
      revision++
    },
    onApply = {
      options.apply(autoBudget, paused)
      onClose()
    },
    onCancel = {
      model.cancel()
      onClose()
    },
    modifier = modifier,
  )
}

private fun fundItems(
  model: BudgetModel,
  roads: String,
  police: String,
  fire: String,
): List<FundItem> =
  listOf(
    FundItem(roads, model.roadPercent, model.roadRequestText, model.roadAllocationText),
    FundItem(police, model.policePercent, model.policeRequestText, model.policeAllocationText),
    FundItem(fire, model.firePercent, model.fireRequestText, model.fireAllocationText),
  )

@Composable
private fun budgetTexts(): BudgetTexts =
  BudgetTexts(
    taxRateHeader = guiText("budgetdlg.tax_rate_hdr"),
    annualReceiptsHeader = guiText("budgetdlg.annual_receipts_hdr"),
    taxRevenue = guiText("budgetdlg.tax_revenue"),
    fundingLevelHeader = guiText("budgetdlg.funding_level_hdr"),
    requestedHeader = guiText("budgetdlg.requested_hdr"),
    allocationHeader = guiText("budgetdlg.allocation_hdr"),
    reset = guiText("budgetdlg.reset"),
    apply = guiText("budgetdlg.continue"),
    cancel = guiText("main.cancel"),
    autoBudget = guiText("budgetdlg.auto_budget"),
    pauseGame = guiText("budgetdlg.pause_game"),
  )
