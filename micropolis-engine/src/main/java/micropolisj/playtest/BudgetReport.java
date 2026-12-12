package micropolisj.playtest;

/** The current budget. */
record BudgetReport(
    int taxPercent,
    int taxIncome,
    DepartmentBudget roads,
    DepartmentBudget fire,
    DepartmentBudget police) {}
