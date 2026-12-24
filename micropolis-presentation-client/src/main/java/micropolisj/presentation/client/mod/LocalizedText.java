package micropolisj.presentation.client.mod;

import static com.google.common.base.Preconditions.checkArgument;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.google.common.collect.ImmutableMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * A text of a mod in one or more languages, by language tag such as {@code pt-BR}. The manifest
 * gives it as a plain English text or as an object of texts.
 */
@EqualsAndHashCode
public final class LocalizedText {

  /** The language every text needs, because players of all other languages fall back to it. */
  static final String ENGLISH = "en";

  /** The texts by language tag. */
  @Getter(AccessLevel.PACKAGE)
  private final Map<String, String> texts;

  private LocalizedText(Map<String, String> texts) {
    this.texts = ImmutableMap.copyOf(texts);
  }

  /** A text that is the same in every language. */
  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  public static LocalizedText ofEnglish(String text) {
    return new LocalizedText(ImmutableMap.of(ENGLISH, text));
  }

  /** The texts by language tag; without an English one, only a check may use the result. */
  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  static LocalizedText byLanguage(Map<String, String> texts) {
    return new LocalizedText(texts);
  }

  /** The text in the language, in a more general form of it, or in English. */
  public String inLanguage(Locale locale) {
    checkArgument(texts.containsKey(ENGLISH), "No English text in %s", texts);
    String tag =
        Locale.lookupTag(List.of(new Locale.LanguageRange(locale.toLanguageTag())), texts.keySet());
    return texts.getOrDefault(tag == null ? ENGLISH : tag, texts.get(ENGLISH));
  }
}
