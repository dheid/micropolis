package micropolisj.presentation.client.forecast;

/** What the preview of a placement shows at the moment. */
public sealed interface PreviewState
    permits NoPreview, RunningPreview, FinishedPreview, FailedPreview {}
