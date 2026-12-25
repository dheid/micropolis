package micropolisj.presentation.client.score.sharing;

/**
 * The row of the settings that removes all published results.
 *
 * @param shown whether there is a row at all
 * @param enabled whether its button can be pressed
 * @param sentence what came of pressing it, empty before
 */
public record RemoveAllView(boolean shown, boolean enabled, String sentence) {}
