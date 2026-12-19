package micropolisj.presentation.client.notification;

/**
 * One line of the message log: its text, how often it was added in a row, its {@code kind} and the
 * {@code date} of the city when it was added last.
 */
public record MessageLine(String text, int count, MessageKind kind, String date) {}
