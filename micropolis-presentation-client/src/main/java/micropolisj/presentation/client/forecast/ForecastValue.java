package micropolisj.presentation.client.forecast;

/**
 * A change as the card shows it.
 *
 * @param text the change with its sign, or that there is no clear one
 */
public record ForecastValue(String text, Verdict verdict) {}
