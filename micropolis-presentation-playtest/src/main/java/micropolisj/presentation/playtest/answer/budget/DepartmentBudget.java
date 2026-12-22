package micropolisj.presentation.playtest.answer.budget;

/** What one department gets of what it asks for. */
public record DepartmentBudget(long percent, int funded, int requested) {}
