package micropolisj.presentation.client.history;

/**
 * A moment as the list shows it.
 *
 * @param branchName the branch it belongs to
 * @param reason why the moment was kept
 */
public record TimeTravelEntry(
    Branch branch, Moment moment, String branchName, String reason, MomentFacts facts) {}
