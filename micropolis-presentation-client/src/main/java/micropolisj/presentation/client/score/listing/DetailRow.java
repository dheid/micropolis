package micropolisj.presentation.client.score.listing;

/**
 * One fact about a result.
 *
 * @param label what it tells
 * @param value what it was, in words or as the language writes a number
 */
public record DetailRow(String label, String value) {}
