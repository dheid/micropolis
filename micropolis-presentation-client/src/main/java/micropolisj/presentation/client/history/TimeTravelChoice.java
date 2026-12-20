package micropolisj.presentation.client.history;

/**
 * What the player asks for in the list of moments.
 *
 * @param place the place of the chosen entry in the view
 * @param discards whether its branch shall be forgotten instead of going back to the moment
 */
public record TimeTravelChoice(int place, boolean discards) {}
