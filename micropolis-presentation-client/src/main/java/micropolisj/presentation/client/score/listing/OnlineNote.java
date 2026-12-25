package micropolisj.presentation.client.score.listing;

/**
 * What the details of a result say about publishing it.
 *
 * @param sentence the state of the result, or why it cannot be published; empty for one that was
 *     never published and can be
 * @param publishable whether the player can publish it now
 */
public record OnlineNote(String sentence, boolean publishable) {}
