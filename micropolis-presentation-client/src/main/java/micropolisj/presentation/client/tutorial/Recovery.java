package micropolisj.presentation.client.tutorial;

/**
 * What an open step says instead of its own text while something it needs is missing, such as a
 * bulldozed power plant or money.
 *
 * @param condition holds while something is missing
 * @param textKey the key of the text that says what to do about it
 */
public record Recovery(StepCondition condition, String textKey) {}
