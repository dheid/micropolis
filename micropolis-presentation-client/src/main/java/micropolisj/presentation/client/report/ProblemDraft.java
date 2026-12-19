package micropolisj.presentation.client.report;

/**
 * What the player writes about a problem, each part may be empty.
 *
 * @param happened what the player saw
 * @param expected what the player expected instead
 * @param steps how the problem can be reproduced
 */
public record ProblemDraft(String happened, String expected, String steps) {}
