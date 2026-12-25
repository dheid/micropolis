package micropolisj.presentation.client.score.comparing;

import static micropolisj.presentation.client.score.comparing.Wording.text;

import java.util.ArrayList;
import java.util.Arrays;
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

  private static final String GROUP_KEY = "score.list_group";

  /** Kept apart from the country of the profile, as choosing one here is only for reading. */
  private static final String COUNTRY_KEY = "score.list_country";

  private static final Pattern COUNTRY_CODE = Pattern.compile("[A-Z]{2}");

  private static final List<ListSpan> SPANS =
      List.of(ListSpan.QUARTER, ListSpan.WEEK, ListSpan.ALL);

  private static final List<GroupKind> GROUPS = List.of(GroupKind.values());

  private final OnlineSources sources;

  private final ChosenBoard chosen;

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
    choices.add(
        new OnlineChoice(
            OnlineFilter.GROUP,
            text("highscore.online.filter.group"),
            GROUPS.stream().map(group -> text("highscore.online.group." + group.name())).toList(),
            GROUPS.indexOf(group())));
    return choices;
  }

  /** Chooses an option; whether that changed anything. */
  boolean choose(OnlineFilter filter, int option) {
    return switch (filter) {
      case CATEGORY, MODE, DIFFICULTY ->
          throw new IllegalArgumentException("a choice of the board: " + filter);
      case SPAN -> keep(SPAN_KEY, SPANS.get(option).name(), span().name());
      case GROUP -> keep(GROUP_KEY, GROUPS.get(option).getStored(), group().getStored());
    };
  }

  boolean chooseCountry(String code) {
    return keep(COUNTRY_KEY, code, countryCode().orElse(""));
  }

  Optional<CountryChosen> country() {
    if (group() != GroupKind.COUNTRY) {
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
    return group() == GroupKind.COUNTRY && countryCode().isEmpty();
  }

  /** What to ask for, nothing while a country is missing. */
  Optional<BoardRequest> request() {
    if (needsCountry()) {
      return Optional.empty();
    }
    ListGroup group =
        switch (group()) {
          case EVERYONE -> ListGroup.everyone();
          case DESKTOP -> ListGroup.platform(Platform.DESKTOP);
          case ANDROID -> ListGroup.platform(Platform.ANDROID);
          case COUNTRY -> ListGroup.country(countryCode().orElseThrow());
        };
    ScoreBoard board = chosen.getBoard();
    Optional<LocalScores> scores = sources.scores().get();
    return Optional.of(
        new BoardRequest(board, span(), group, OwnResults.asked(scores, board).orElse(null)));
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

  private GroupKind group() {
    String stored = sources.preferences().get(GROUP_KEY, "");
    return Arrays.stream(GroupKind.values())
        .filter(group -> group.getStored().equals(stored))
        .findFirst()
        .orElse(GroupKind.EVERYONE);
  }

  /** The country chosen here, or at first that of the profile. */
  private Optional<String> countryCode() {
    String stored = sources.preferences().get(COUNTRY_KEY, "");
    return Optional.of(stored)
        .filter(code -> COUNTRY_CODE.matcher(code).matches())
        .or(() -> sources.profileCountry().get())
        .filter(code -> COUNTRY_CODE.matcher(code).matches());
  }
}
