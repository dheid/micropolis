package micropolisj.presentation.playtest.answer.loan;

/** What a loan command moved, which may be less than asked, and the debt after it. */
public record LoanOutcome(int amount, int debt) {}
