package micropolisj.presentation.client.query;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import micropolisj.presentation.client.text.GuiStrings;

/** What a query rates at a place, in the order of the card. */
@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum ZoneMeasure {
  DENSITY("query.density", /* worseWhenHigher= */ false),
  VALUE("query.value", /* worseWhenHigher= */ false),
  CRIME("query.crime", /* worseWhenHigher= */ true),
  POLLUTION("query.pollution", /* worseWhenHigher= */ true),
  GROWTH("query.growth", /* worseWhenHigher= */ false),
  VISITS("query.visits", /* worseWhenHigher= */ false),
  TRAFFIC("query.traffic", /* worseWhenHigher= */ true);

  /** The key of its name among the texts of the interface. */
  private final String labelKey;

  /** Whether a higher level is bad news, as crime and pollution are. */
  private final boolean worseWhenHigher;

  /** Its name for the player, for example "Crime". */
  public String label() {
    return GuiStrings.STRINGS.getString(labelKey);
  }
}
