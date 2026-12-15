package micropolisj.presentation.playtest.answer;

/** The current budget. */
public record BudgetReport(
    int taxPercent,
    int taxIncome,
    DepartmentBudget roads,
    DepartmentBudget fire,
    DepartmentBudget police) {}
