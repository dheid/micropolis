package micropolisj.presentation.client.forecast;

/** The forecast of the placement is being computed. */
public record RunningPreview(Placement placement) implements PreviewState {}
