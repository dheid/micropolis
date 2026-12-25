package micropolisj.presentation.client.score.profile;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.random.RandomGenerator;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.online.ListedName;
import micropolisj.presentation.client.setting.PreferenceStore;

/**
 * What a player shows of themselves in the online lists, kept in the settings: a name by lot and,
 * if they choose one, a country. The language of the system says nothing about the country.
 */
@RequiredArgsConstructor
public final class ScoreProfile implements ShownProfile {
  private static final String NAME_KEY = "score.name";
  private static final String COUNTRY_KEY = "score.country";
  private static final Set<String> COUNTRIES = Set.of(Locale.getISOCountries());

  private final PreferenceStore preferences;
  private final RandomGenerator random;

  /** The name of the player, rolled and stored when there is none yet that this game can show. */
  @Override
  public ListedName name() {
    Optional<ListedName> stored = storedName();
    if (stored.isPresent()) {
      return stored.get();
    }
    rollName();
    return storedName().orElseThrow();
  }

  /** Takes another name; entries already in a list keep theirs. */
  public void rollName() {
    preferences.store(NAME_KEY, PublicName.roll(random).wireForm());
  }

  /** The chosen country as its ISO 3166 code. */
  @Override
  public Optional<String> country() {
    String stored = preferences.get(COUNTRY_KEY, "");
    return COUNTRIES.contains(stored) ? Optional.of(stored) : Optional.empty();
  }

  public void chooseCountry(String code) {
    checkArgument(COUNTRIES.contains(code), "no such country: %s", code);
    preferences.store(COUNTRY_KEY, code);
  }

  public void clearCountry() {
    preferences.forget(COUNTRY_KEY);
  }

  private Optional<ListedName> storedName() {
    return ListedName.fromWireForm(preferences.get(NAME_KEY, "")).filter(PublicName::hasWords);
  }
}
