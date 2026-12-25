package micropolisj.presentation.client.score.listing;

/**
 * What the details of a result say about publishing it.
 *
 * @param sentence the state of the result, or why it cannot be published; empty for one that was
 *     never published and can be
 * @param publishable whether the player can publish it now
 * @param removable whether the player can remove it from the Internet now
 * @param busy whether a request to remove is under way, so that nothing else can be asked
 */
public record OnlineNote(String sentence, boolean publishable, boolean removable, boolean busy) {

  /** A note about a result that is not on the Internet. */
  public OnlineNote(String sentence, boolean publishable) {
    this(sentence, publishable, /* removable= */ false, /* busy= */ false);
  }
}
