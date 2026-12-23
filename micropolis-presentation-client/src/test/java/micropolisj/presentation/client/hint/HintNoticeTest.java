package micropolisj.presentation.client.hint;

import static micropolisj.presentation.client.hint.HintSite.buildHomes;
import static micropolisj.presentation.client.hint.HintSite.flatCity;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.STRING;

import java.util.Locale;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** The notice of a hint while it is open, and the city the hints follow. */
class HintNoticeTest {
  private final Locale previous = Locale.getDefault();
  private final HintTown town = new HintTown();

  @AfterEach
  void restoreLocale() {
    Locale.setDefault(previous);
  }

  private void openBoltHint() {
    buildHomes(town.getCity());
    town.census();
  }

  @Test
  void hearsTheCensusOfItsCity() {
    buildHomes(town.getCity());

    town.runTwoYears();

    assertThat(town.title()).isEqualTo("A Zone Without Power");
  }

  @Test
  void wordsTheOpenHintInTheNewLanguage() {
    openBoltHint();
    Locale.setDefault(Locale.GERMAN);

    town.getBoard().languageChanged();

    assertThat(town.title()).isEqualTo("Zone ohne Strom");
  }

  @Test
  void wordsTheLineInTheListInTheNewLanguage() {
    openBoltHint();

    Locale.setDefault(Locale.GERMAN);

    assertThat(town.lines()).singleElement(STRING).startsWith("Der Blitz");
  }

  @Test
  void closesTheHintWhenTheCityTurnsClassic() {
    openBoltHint();

    town.getCity().getSettings().setMode(GameMode.CLASSIC);

    assertThat(town.title()).isEmpty();
  }

  @Test
  void closesTheHintAtTheNextCensusOnceHintsAreSwitchedOff() {
    openBoltHint();
    town.getSettings().setOptions(town.getSettings().getOptions().withHints(false));

    town.census();

    assertThat(town.title()).isEmpty();
  }

  @Test
  void releasesTheCityItFollowedBefore() {
    ReleaseProbe probe = followAndLeaveACity();

    assertThat(probe.isReleased()).isTrue();
  }

  private ReleaseProbe followAndLeaveACity() {
    City left = flatCity();
    buildHomes(left);
    town.getHints().follow(HintSite.watched(left));
    town.census();
    town.getHints().follow(HintSite.watched(town.getCity()));
    town.getBoard().dismiss();
    return new ReleaseProbe(left.getCityMap());
  }
}
