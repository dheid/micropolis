package micropolisj.presentation.client.persistence;

/**
 * The ways back to an earlier state of the city: an autosave and the checkpoint before a disaster.
 */
public record Restores(AutosaveRestore autosaves, CheckpointRestore checkpoints) {}
