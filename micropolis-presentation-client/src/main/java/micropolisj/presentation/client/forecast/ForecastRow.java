package micropolisj.presentation.client.forecast;

import org.jspecify.annotations.Nullable;

/**
 * A measure of the card with its changes.
 *
 * @param around the change near the place, {@code null} for a measure of the city as a whole
 */
public record ForecastRow(
    ForecastMeasure measure, @Nullable ForecastValue around, ForecastValue city) {}
