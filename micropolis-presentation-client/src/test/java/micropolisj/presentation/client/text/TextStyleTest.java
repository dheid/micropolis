package micropolisj.presentation.client.text;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** The texts follow the writing rules of the UI guidelines. */
class TextStyleTest {

  private static final List<String> BUNDLES =
      List.of("CityMessages", "CityStrings", "GuiStrings", "StatusMessages");

  private static final List<String> LANGUAGES =
      List.of("", "_bn", "_de", "_es", "_fr", "_hi", "_ja", "_pt_BR", "_sv", "_zh_CN");

  private static final Pattern NOT_A_TEXT =
      Pattern.compile(
          ".*\\.(key|shortcut|icon|selected_icon|flat_icon|border|bgcolor)"
              + "|(graph_button|legend_image)\\..*");

  /** Legal notices and proper names keep their own writing. */
  private static final Set<String> OWN_WRITING =
      Set.of("about.license_notice", "about.link.website", "about.trademark", "zone.24");

  /** Menu items whose dialog waits for input before anything happens. */
  private static final Set<String> OPEN_A_DIALOG = Set.of("menu.options.settings");

  private static final Set<String> ABBREVIATIONS = Set.of("OK", "CTY");

  private static final Set<String> MINOR_WORDS =
      Set.of("a", "an", "and", "as", "at", "by", "for", "in", "of", "on", "or", "per", "the", "to");

  /** Values that are inserted into a sentence. */
  private static final Set<String> FRAGMENTS = Set.of("about.unknown", "messages.repeated");

  private static final Pattern SENTENCE = Pattern.compile("(?s).*(\n.*|[.?!]|\\. .*)");

  private static final Pattern ALL_CAPITALS =
      Pattern.compile("\\b\\p{Lu}{2,}\\b", Pattern.UNICODE_CHARACTER_CLASS);

  private static final Pattern WORD = Pattern.compile("[A-Za-z]+(['’][a-z]+)?");

  @Test
  void usesTheEllipsisCharacter() {
    assertThat(texts(LANGUAGES)).filteredOn(text -> text.value().contains("...")).isEmpty();
  }

  @Test
  void endsMenuItemsThatOpenDialogsWithAnEllipsis() {
    assertThat(texts(LANGUAGES))
        .filteredOn(text -> OPEN_A_DIALOG.contains(text.key()))
        .allMatch(text -> text.value().endsWith("…"));
  }

  @Test
  void avoidsLatinAbbreviationsInEnglish() {
    assertThat(texts(List.of("")))
        .filteredOn(text -> text.value().matches("(?s).*\\b(e\\.g|i\\.e|etc)\\b.*"))
        .isEmpty();
  }

  @Test
  void writesNoEnglishWordInAllCapitals() {
    assertThat(texts(List.of("")))
        .filteredOn(text -> !OWN_WRITING.contains(text.key()))
        .filteredOn(text ->
            words(text.value()).stream()
                .anyMatch(word ->
                    word.length() > 1
                        && word.chars().allMatch(Character::isUpperCase)
                        && !ABBREVIATIONS.contains(word)))
        .isEmpty();
  }

  @Test
  void writesNoShortLabelInAllCapitalsInAnyLanguage() {
    assertThat(texts(LANGUAGES))
        .filteredOn(text -> text.key().endsWith("_years"))
        .noneMatch(text -> ALL_CAPITALS.matcher(text.value()).find());
  }

  @Test
  void writesEnglishLabelsInTitleCase() {
    assertThat(texts(List.of("")))
        .filteredOn(text -> !OWN_WRITING.contains(text.key()) && !FRAGMENTS.contains(text.key()))
        .filteredOn(text -> !SENTENCE.matcher(text.value()).matches())
        .filteredOn(text ->
            words(text.value()).stream()
                .anyMatch(
                    word -> Character.isLowerCase(word.charAt(0)) && !MINOR_WORDS.contains(word)))
        .isEmpty();
  }

  private static List<String> words(String value) {
    return WORD.matcher(value.replaceAll("\\{[^}]*}|<[^>]*>|\\.\\w+", " "))
        .results()
        .map(MatchResult::group)
        .toList();
  }

  private static List<Text> texts(List<String> languages) {
    List<Text> texts = new ArrayList<>();
    BUNDLES.stream()
        .flatMap(bundle -> languages.stream().map(language -> bundle + language))
        .forEach(name -> texts.addAll(textsOf(name)));
    return texts;
  }

  private static List<Text> textsOf(String name) {
    Properties properties = load(name);
    return properties.stringPropertyNames().stream()
        .filter(key -> !NOT_A_TEXT.matcher(key).matches())
        .sorted()
        .map(key -> new Text(name, key, properties.getProperty(key)))
        .toList();
  }

  private static Properties load(String name) {
    Properties properties = new Properties();
    try (InputStream in =
            TextStyleTest.class.getResourceAsStream("/strings/" + name + ".properties");
        Reader reader = new InputStreamReader(checkNotNull(in, name), StandardCharsets.UTF_8)) {
      properties.load(reader);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read bundle " + name, e);
    }
    return properties;
  }
}
