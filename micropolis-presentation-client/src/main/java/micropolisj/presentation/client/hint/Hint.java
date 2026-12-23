package micropolisj.presentation.client.hint;

import static micropolisj.gameplay.event.MicropolisMessage.BROWNOUTS_REPORT;
import static micropolisj.gameplay.event.MicropolisMessage.NEED_STATIONS;
import static micropolisj.gameplay.event.MicropolisMessage.ZONES_LOST_POWER;

import java.util.EnumSet;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CityOptions;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.tutorial.lesson.GettingStartedLesson;
import micropolisj.presentation.client.tutorial.lesson.MoneyLesson;
import micropolisj.presentation.client.tutorial.lesson.SmogLesson;
import org.jspecify.annotations.Nullable;

/**
 * The situations that are explained the first time they happen, the most urgent first. The names
 * are stored and are part of the keys of their texts, so they stay.
 */
@RequiredArgsConstructor
@Getter(AccessLevel.PACKAGE)
public enum Hint {
  NO_FUNDS(null, null),
  BROWNOUT(BROWNOUTS_REPORT, BROWNOUTS_REPORT),
  UNPOWERED_ZONE(null, ZONES_LOST_POWER),
  ROADLESS_ZONE(null, null),
  NO_DESTINATION(null, null),
  RAILS_WITHOUT_STATION(NEED_STATIONS, NEED_STATIONS);

  /** The message that reports the situation, which is only a line of text; null for none. */
  private final @Nullable MicropolisMessage raisedBy;

  /** The message whose layer of the small map shows the situation; null for none. */
  private final @Nullable MicropolisMessage shownAs;

  /** The hints about what the lesson with the key explains itself. */
  static Set<Hint> explainedBy(String lesson) {
    return switch (lesson) {
      case GettingStartedLesson.KEY ->
          EnumSet.of(NO_FUNDS, UNPOWERED_ZONE, ROADLESS_ZONE, NO_DESTINATION);
      case MoneyLesson.KEY -> EnumSet.of(NO_FUNDS);
      case SmogLesson.KEY -> EnumSet.of(RAILS_WITHOUT_STATION);
      default -> EnumSet.noneOf(Hint.class);
    };
  }

  /** Whether a city with the settings plays with what the hint explains. */
  boolean isExplainedIn(CityOptions options) {
    boolean rulesOn =
        switch (this) {
          case ROADLESS_ZONE -> options.has(CityRule.ZONES_NEED_ROADS);
          case NO_DESTINATION -> options.has(CityRule.CHEAPEST_ROUTES);
          case RAILS_WITHOUT_STATION ->
              options.has(CityRule.TRAIN_STATIONS) && options.has(CityRule.CHEAPEST_ROUTES);
          default -> true;
        };
    return rulesOn && options.mode() == GameMode.MODERN;
  }
}
