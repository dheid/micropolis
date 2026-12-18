package micropolisj.presentation.client.notification;

/** One line of the message log: its text and how often it was added in a row. */
public record MessageLine(String text, int count) {}
