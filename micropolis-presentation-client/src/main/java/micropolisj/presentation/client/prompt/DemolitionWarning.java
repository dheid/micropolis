package micropolisj.presentation.client.prompt;

/**
 * What the player should know before bulldozing a large building or a landmark.
 *
 * @param zonesLosingPower the zones that stay, but lose their power with the building
 * @param undoable whether the player can bring the building back
 * @param landmark whether it is a landmark and no large building
 */
public record DemolitionWarning(int zonesLosingPower, boolean undoable, boolean landmark) {

  /** The warning before a large building is bulldozed. */
  public DemolitionWarning(int zonesLosingPower, boolean undoable) {
    this(zonesLosingPower, undoable, /* landmark= */ false);
  }
}
