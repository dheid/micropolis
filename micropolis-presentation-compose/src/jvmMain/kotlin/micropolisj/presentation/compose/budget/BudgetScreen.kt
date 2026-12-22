package micropolisj.presentation.compose.budget

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import micropolisj.presentation.client.budget.AmountTone as ClientTone
import micropolisj.presentation.client.budget.BalanceTable
import micropolisj.presentation.client.budget.BudgetModel
import micropolisj.presentation.client.budget.BudgetOptionsModel
import micropolisj.presentation.client.budget.LoanModel
import micropolisj.presentation.compose.guiText

private const val ROADS = 0
private const val POLICE = 1

/**
 * The budget form on the [model] of the city: the rates take effect in the city at once, and the
 * expected year of the balance follows them; Escape and [onClose] after a cancel take them back,
 * Apply gives the options to [options]. The [loan] section shows while the model says so; borrowing
 * and repaying take effect at once and are no part of what Reset and Cancel take back.
 */
@Composable
internal fun BudgetScreen(
  model: BudgetModel,
  options: BudgetOptionsModel,
  loan: LoanModel,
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
  val balance = remember(model, revision) { balanceItems(model.balance) }
  val loanItems = loanItems(loan)
  val taxGrowth = model.taxGrowth.orElse(null)?.let { guiText(it.key) }
  BudgetContent(
    texts = texts,
    taxRate = model.taxRate,
    taxRevenue = model.taxRevenueText,
    taxGrowth = taxGrowth,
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
    balance = balance,
    loan = loanItems,
    onBorrow = {
      loan.borrow()
      revision++
    },
    onRepay = {
      loan.repay()
      revision++
    },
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

// not remembered: the model reads the numbers from the city at each call, and every change of the
// form recomposes the screen
@Composable
private fun loanItems(loan: LoanModel): LoanItems? {
  if (!loan.isShown) return null
  val step = LoanModel.getStepText()
  return LoanItems(
    guiText("budgetdlg.loan_section"),
    listOf(
      LoanLine(guiText("budgetdlg.debt"), loan.debtText),
      LoanLine(guiText("budgetdlg.available_credit"), loan.availableCreditText),
      LoanLine(
        guiText("budgetdlg.interest_due", LoanModel.getInterestPercent()),
        loan.interestDueText,
      ),
    ),
    guiText("budgetdlg.borrow", step),
    guiText("budgetdlg.repay", step),
    loan.canBorrow(),
    loan.canRepay(),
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

private fun balanceItems(table: BalanceTable): BalanceItems =
  BalanceItems(
    table.title(),
    table.rows(),
    table.years().map { year ->
      BalanceColumnItem(year.header(), year.cells().map { AmountItem(it.text(), tone(it.tone())) })
    },
  )

private fun tone(tone: ClientTone): AmountTone =
  when (tone) {
    ClientTone.NEUTRAL -> AmountTone.NEUTRAL
    ClientTone.GAIN -> AmountTone.GAIN
    ClientTone.LOSS -> AmountTone.LOSS
  }

@Composable
private fun budgetTexts(): BudgetTexts =
  BudgetTexts(
    taxesSection = guiText("budgetdlg.taxes_section"),
    taxRateHeader = guiText("budgetdlg.tax_rate_hdr"),
    annualReceiptsHeader = guiText("budgetdlg.annual_receipts_hdr"),
    fundingSection = guiText("budgetdlg.funding_section"),
    departmentHeader = guiText("budgetdlg.department_hdr"),
    levelHeader = guiText("budgetdlg.level_hdr"),
    requestedHeader = guiText("budgetdlg.requested_hdr"),
    allocationHeader = guiText("budgetdlg.allocation_hdr"),
    cashFlowSection = guiText("budgetdlg.cash_flow_section"),
    reset = guiText("budgetdlg.reset"),
    apply = guiText("budgetdlg.continue"),
    cancel = guiText("main.cancel"),
    autoBudget = guiText("budgetdlg.auto_budget"),
    pauseGame = guiText("budgetdlg.pause_game"),
  )
