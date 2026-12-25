package micropolisj.presentation.client.text;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** The texts follow the writing rules of the UI guidelines. */
class TextStyleTest {

  private static final List<String> LANGUAGES =
      List.of("", "_bn", "_de", "_es", "_fr", "_hi", "_ja", "_pt_BR", "_sv", "_zh_CN");

  /** Legal notices and proper names keep their own writing. */
  private static final Set<String> OWN_WRITING =
      Set.of("about.license_notice", "about.link.website", "about.trademark", "zone.24");

  /** Menu items whose dialog waits for input before anything happens. */
  private static final Set<String> OPEN_A_DIALOG =
      Set.of("menu.game.settings", "menu.options.mode.rules", "menu.options.goals");

  private static final Set<String> ABBREVIATIONS = Set.of("OK", "CTY", "JSON", "SPDX", "MPC");

  private static final Set<String> MINOR_WORDS =
      Set.of("a", "an", "and", "as", "at", "by", "for", "in", "of", "on", "or", "per", "the", "to");

  /** Values that are inserted into a sentence. */
  private static final Set<String> FRAGMENTS =
      Set.of(
          "about.unknown",
          // a line of the evaluation and the causes it names
          "evaluation.score_loss",
          "score_loss.MISSING_STADIUM",
          "score_loss.MISSING_AIRPORT",
          "score_loss.MISSING_SEAPORT",
          "score_loss.UNDERFUNDED_ROADS",
          "score_loss.UNDERFUNDED_POLICE",
          "score_loss.UNDERFUNDED_FIRE_DEPARTMENT",
          "score_loss.LOW_RESIDENTIAL_DEMAND",
          "score_loss.LOW_COMMERCIAL_DEMAND",
          "score_loss.LOW_INDUSTRIAL_DEMAND",
          "score_loss.SHRINKING_POPULATION",
          "score_loss.FIRES",
          "score_loss.TAXES",
          "score_loss.UNPOWERED_ZONES",
          // a sentence with plural forms that ends inside its choice, part of the demolition
          // question
          "demolish.power",
          // the same for the dark zones of a power outage
          "ZONES_LOST_POWER.count",
          "messages.repeated",
          "map.cursor",
          "map.reach",
          "map.served",
          // values of the status bar below a caption
          "main.progress_value",
          "main.progress_reached",
          // how far a goal is, after its name
          "goals.progress",
          // the states of the fold that shows the rules of the highscores
          // why a published result was refused, after "Refused:" in its row
          "highscore.online.short.DAMAGED",
          "highscore.online.short.TOO_LONG",
          "highscore.online.short.IMPOSSIBLE_MOVE",
          "highscore.online.short.VALUE_DIFFERS",
          "highscore.online.short.WRONG_START",
          "highscore.online.short.AIDED",
          "highscore.online.short.OTHER_VERSION",
          "highscore.online.short.TIMEOUT",
          "highscore.online.short.CLOSED",
          "highscore.online.short.DUPLICATE",
          "highscore.online.short.UNKNOWN",
          "highscore.rules.expanded",
          "highscore.rules.collapsed",
          "goals.not_yet",
          "goals.reached",
          // the trend of a measure, after its name and value
          "measures.trend.BETTER",
          "measures.trend.WORSE",
          "measures.trend.UNCHANGED",
          "measures.trend.UNKNOWN",
          // the short lines and names of the online lists
          "highscore.online.entries",
          "highscore.online.gap",
          "highscore.online.loading",
          "highscore.online.next",
          "highscore.online.place.top",
          "highscore.online.would",
          "highscore.online.would.top",
          "highscore.online.you.absent",
          "highscore.online.you.unpublished",
          // what a result of the highscores means: a value and the short lines about its place
          "highscore.points",
          "highscore.weeks",
          "highscore.years",
          "highscore.next",
          "highscore.best",
          "highscore.share",
          "highscore.this_city",
          "highscore.row_this_city",
          // the sentence of the comparison with the best city, and the message about five years
          "highscore.lead.label",
          "highscore.lead.ahead",
          "highscore.lead.behind",
          "highscore.lead.level",
          "highscore.sector_record",
          // the row of a challenge in the place of the comparison
          "highscore.challenge.row.points",
          "highscore.challenge.row.enough",
          "highscore.challenge.row.weeks",
          // the own best below the map of the week in the "new city" window
          "welcome.weekly_best",
          // the lines of the card of a scenario below its goal, and the parts of the time left
          "scenarios.card.needed.FEWER_THAN",
          "scenarios.card.needed.MORE_THAN",
          "scenarios.card.years",
          "scenarios.card.months",
          "scenarios.card.left",
          "scenarios.card.met",
          "chronicle.citizens",
          "chronicle.count",
          // the inhabitants in the caption of a picture
          "photo.people",
          // the course after the level of the traffic of a road
          "query.traffic.RISING",
          "query.traffic.EASING");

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
    return BundleTexts.texts(languages);
  }
}
