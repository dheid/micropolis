package micropolisj.presentation.client.forecast;

/** The placement could not be forecast; the player can still build it. */
public record FailedPreview(Placement placement) implements PreviewState {}
