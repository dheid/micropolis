package micropolisj.presentation.playtest.answer.budget;

import micropolisj.presentation.playtest.answer.loan.LoanReport;
import org.jspecify.annotations.Nullable;

/**
 * The current budget.
 *
 * @param loan the loan; left out while the rule is off and the city owes nothing, so that the
 *     answers of classic cities stay as they are
 */
public record BudgetReport(
    int taxPercent,
    int taxIncome,
    DepartmentBudget roads,
    DepartmentBudget fire,
    DepartmentBudget police,
    @Nullable LoanReport loan) {}
