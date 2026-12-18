package micropolisj.presentation.client.notification;

/**
 * One line of the table of a queried zone.
 *
 * @param label what the line is about, for example the density
 * @param value what the query found
 */
public record ZoneRow(String label, String value) {}
