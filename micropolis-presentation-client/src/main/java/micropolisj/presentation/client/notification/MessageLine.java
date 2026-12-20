package micropolisj.presentation.client.notification;

import org.jspecify.annotations.Nullable;

/**
 * One line of the message log: its text, how often it was added in a row, its {@code kind} and the
 * {@code date} of the city when it was added last; {@code place} leads to where it happened, if it
 * happened somewhere.
 */
public record MessageLine(
    String text, int count, MessageKind kind, String date, @Nullable PlacedMessage place) {}
