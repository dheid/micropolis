package micropolisj.presentation.client.bestcity;

import micropolisj.presentation.client.text.GuiStrings;

/** What the row that compares the city can say. */
@FunctionalInterface
public interface RowText {

  /** The words, in the language of the game at the time of asking. */
  String text();

  /** The heading of the row. */
  default String label() {
    return GuiStrings.STRINGS.getString("highscore.lead.label");
  }
}
