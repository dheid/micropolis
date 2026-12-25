package micropolisj.presentation.client.score.comparing;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.presentation.client.score.reading.BoardRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The list of a country. */
class OnlineCountryTest {

  private static final int COUNTRY = 3;

  private final Comparing comparing = new Comparing();

  @BeforeEach
  void english() {
    Locale.setDefault(Locale.US);
  }

  private OnlineModel countries() {
    OnlineModel model = comparing.shown();
    model.choose(OnlineFilter.GROUP, COUNTRY);
    return model;
  }

  @Test
  void startsWithTheCountryOfTheProfile() {
    comparing.setProfileCountry("SE");
    countries();

    assertThat(comparing.getReader().last().group().pathPart()).isEqualTo("country-se");
  }

  @Test
  void asksNothingWhileNoCountryIsChosen() {
    countries();

    assertThat(comparing.getReader().getRequests()).hasSize(1);
  }

  @Test
  void saysThatACountryIsToBeChosen() {
    assertThat(countries().view().summary()).containsExactly("Choose a country to see its list.");
  }

  @Test
  void asksForTheChosenCountry() {
    countries().chooseCountry("JP");

    assertThat(comparing.getReader().getRequests())
        .extracting(BoardRequest::group)
        .extracting("pathPart")
        .containsExactly("everyone", "country-jp");
  }

  @Test
  void neverChangesTheCountryThatWouldBePublished() {
    countries().chooseCountry("JP");

    assertThat(comparing.getPreferences().get("score.country", "none")).isEqualTo("none");
  }

  @Test
  void namesTheChosenCountry() {
    comparing.setProfileCountry("SE");

    assertThat(countries().view().country()).map(CountryChosen::label).contains("Country: Sweden");
  }

  @Test
  void offersNoCountryThatIsNone() {
    assertThat(countries().view().country().orElseThrow().countries())
        .extracting("code")
        .doesNotContain("");
  }
}
