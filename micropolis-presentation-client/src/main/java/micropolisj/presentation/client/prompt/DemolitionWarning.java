package micropolisj.presentation.client.prompt;

/**
 * What the player should know before bulldozing a large building.
 *
 * @param zonesLosingPower the zones that stay, but lose their power with the building
 * @param undoable whether the player can bring the building back
 */
public record DemolitionWarning(int zonesLosingPower, boolean undoable) {}
