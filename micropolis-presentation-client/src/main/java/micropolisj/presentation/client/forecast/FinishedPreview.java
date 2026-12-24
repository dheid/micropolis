package micropolisj.presentation.client.forecast;

/** The forecast of the placement is ready. */
public record FinishedPreview(Placement placement, ForecastOutcome outcome)
    implements PreviewState {}
