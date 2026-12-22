package micropolisj.presentation.client.settingspanel;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import micropolisj.presentation.client.setting.EffectSwitch;

/**
 * What the player typed to narrow the list of the effects of the modern mode in the settings: a row
 * stays while one of its texts (its name, the note below it) contains the typed text, whatever the
 * case. An empty query keeps every row.
 */
public final class EffectFilter {
  private final Locale locale;
  private final String needle;

  /**
   * Filters by {@code query} (spaces around it do not count), compared in the rules of {@code
   * locale}.
   */
  public EffectFilter(String query, Locale locale) {
    this.locale = locale;
    this.needle = query.strip().toLowerCase(locale);
  }

  /** Whether there is a query, so that the list is narrowed. */
  public boolean isActive() {
    return !needle.isEmpty();
  }

  /** Whether the query is part of one of the {@code texts} that a row shows. */
  public boolean matches(String... texts) {
    for (String text : texts) {
      if (text.toLowerCase(locale).contains(needle)) {
        return true;
      }
    }
    return false;
  }

  /** The {@code effects} one of whose {@code texts} matches, in their order. */
  public List<EffectSwitch> apply(
      List<EffectSwitch> effects, Function<EffectSwitch, List<String>> texts) {
    return effects.stream()
        .filter(effect -> matches(texts.apply(effect).toArray(String[]::new)))
        .toList();
  }
}
