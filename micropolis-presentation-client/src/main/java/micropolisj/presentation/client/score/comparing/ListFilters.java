package micropolisj.presentation.client.score.comparing;

import static micropolisj.presentation.client.score.comparing.Wording.text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.LocalScores;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.online.ListGroup;
import micropolisj.presentation.client.score.online.ListSpan;
import micropolisj.presentation.client.score.online.Platform;
import micropolisj.presentation.client.score.reading.BoardRequest;
import micropolisj.presentation.client.score.sharing.CountryChoice;
import micropolisj.presentation.client.score.sharing.CountryChoices;
import micropolisj.presentation.client.text.LocalizedNumbers;

/** The span, the group and the country chosen above the list, which are kept. */
@RequiredArgsConstructor
final class ListFilters {

  private static final String SPAN_KEY = "score.list_span";

  /** Kept apart from the country of the profile, as choosing one here is only for reading. */
  private static final String COUNTRY_KEY = "score.list_country";

  private static final Pattern COUNTRY_CODE = Pattern.compile("[A-Z]{2}");

  private static final List<ListSpan> SPANS =
      List.of(ListSpan.QUARTER, ListSpan.WEEK, ListSpan.ALL);

  private final OnlineSources sources;

  private final ChosenBoard chosen;

  private final ChosenGroup group;

  List<OnlineChoice> list() {
    List<OnlineChoice> choices = new ArrayList<>();
    if (chosen.getBoard().category() != ScoreCategory.WEEKLY) {
      choices.add(
          new OnlineChoice(
              OnlineFilter.SPAN,
              text("highscore.online.filter.span"),
              SPANS.stream().map(span -> text("highscore.online.span." + span.name())).toList(),
              SPANS.indexOf(span())));
    }
    List<GroupKind> offered = group.offered();
    choices.add(
        new OnlineChoice(
            OnlineFilter.GROUP,
            text("highscore.online.filter.group"),
            offered.stream().map(kind -> text("highscore.online.group." + kind.name())).toList(),
            offered.indexOf(group.get())));
    return choices;
  }

  /** Chooses an option; whether that changed anything. */
  boolean choose(OnlineFilter filter, int option) {
    return switch (filter) {
      case CATEGORY, MODE, DIFFICULTY ->
          throw new IllegalArgumentException("a choice of the board: " + filter);
      case SPAN -> keep(SPAN_KEY, SPANS.get(option).name(), span().name());
      case GROUP -> group.choose(option);
    };
  }

  boolean chooseCountry(String code) {
    return keep(COUNTRY_KEY, code, countryCode().orElse(""));
  }

  Optional<CountryChosen> country() {
    if (group.get() != GroupKind.COUNTRY) {
      return Optional.empty();
    }
    Locale locale = LocalizedNumbers.gameLocale();
    List<CountryChoice> countries =
        CountryChoices.all(locale).stream().filter(choice -> !choice.code().isEmpty()).toList();
    String label =
        countryCode()
            .map(code -> CountryChoices.name(code, locale))
            .map(name -> text("highscore.online.country", name))
            .orElseGet(() -> text("highscore.publish.country.change"));
    return Optional.of(new CountryChosen(label, countries, countryCode().orElse("")));
  }

  /** Whether the list of a country is chosen, but no country yet. */
  boolean needsCountry() {
    return group.get() == GroupKind.COUNTRY && countryCode().isEmpty();
  }

  /** What to ask for, nothing while a country is missing. */
  Optional<BoardRequest> request() {
    if (needsCountry()) {
      return Optional.empty();
    }
    ListGroup listed =
        switch (group.get()) {
          case EVERYONE -> ListGroup.everyone();
          case DESKTOP -> ListGroup.platform(Platform.DESKTOP);
          case ANDROID -> ListGroup.platform(Platform.ANDROID);
          case COUNTRY -> ListGroup.country(countryCode().orElseThrow());
          case FRIENDS -> ListGroup.friends(sources.profile().groupHash().orElseThrow());
        };
    ScoreBoard board = chosen.getBoard();
    Optional<LocalScores> scores = sources.scores().get();
    return Optional.of(
        new BoardRequest(board, span(), listed, OwnResults.asked(scores, board).orElse(null)));
  }

  private boolean keep(String key, String next, String current) {
    if (next.equals(current)) {
      return false;
    }
    sources.preferences().store(key, next);
    return true;
  }

  private ListSpan span() {
    String stored = sources.preferences().get(SPAN_KEY, "");
    return SPANS.stream()
        .filter(span -> span.name().equals(stored))
        .findFirst()
        .orElse(ListSpan.QUARTER);
  }

  /** The country chosen here, or at first that of the profile. */
  private Optional<String> countryCode() {
    String stored = sources.preferences().get(COUNTRY_KEY, "");
    return Optional.of(stored)
        .filter(code -> COUNTRY_CODE.matcher(code).matches())
        .or(() -> sources.profile().country())
        .filter(code -> COUNTRY_CODE.matcher(code).matches());
  }
}
