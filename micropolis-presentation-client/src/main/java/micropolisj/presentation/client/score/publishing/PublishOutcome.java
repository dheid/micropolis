package micropolisj.presentation.client.score.publishing;

/** What became of the wish to publish a result. */
public sealed interface PublishOutcome permits ServerAnswer, NotSent {}
