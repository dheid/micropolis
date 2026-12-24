package micropolisj.presentation.client.ambience;

/**
 * Something that is heard behind the city, such as its traffic or the birds. Not every source has
 * to look at the tiles: the weather, for example, can say how loud the rain is.
 */
@FunctionalInterface
interface AmbienceSource {
  /** Says which loops and single sounds of this source could be heard at the moment. */
  void addTo(AmbienceMix mix, AmbienceMoment moment);
}
