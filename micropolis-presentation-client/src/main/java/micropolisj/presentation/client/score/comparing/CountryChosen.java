package micropolisj.presentation.client.score.comparing;

import java.util.List;
import micropolisj.presentation.client.score.sharing.CountryChoice;

/**
 * The choice of the country whose list is read. It is not the country that the player publishes.
 *
 * @param label says which country is chosen
 * @param countries the countries to choose from
 * @param code the chosen one, empty for none
 */
public record CountryChosen(String label, List<CountryChoice> countries, String code) {

  /** Keeps a copy of the countries. */
  public CountryChosen {
    countries = List.copyOf(countries);
  }
}
