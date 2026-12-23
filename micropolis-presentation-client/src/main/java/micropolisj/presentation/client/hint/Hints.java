package micropolisj.presentation.client.hint;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.presentation.client.notification.MessageLog;
import micropolisj.presentation.client.notification.NotificationBoard;
import micropolisj.presentation.client.notification.PlacedMessage;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.client.tutorial.EndReason;
import micropolisj.presentation.client.tutorial.Tutorial;
import org.jspecify.annotations.Nullable;

/**
 * Explains what happens for the first time in the city in play: a notice and a line of the message
 * list, each hint once across all cities. It looks at the city at the monthly census and never
 * covers another notice. After a notice is closed, a census passes before the next hint opens. Call
 * it on the UI thread only.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class Hints implements CityListener {
  private final UserSettings settings;
  private final NotificationBoard board;
  private final MessageLog log;
  private final Tutorial tutorial;
  private final Situations situations;
  private @Nullable Hint opened;
  private boolean noticeShown;
  private boolean quiet;

  /** Explains what happens in {@code city}, and in the cities it is told to follow. */
  public static Hints watching(
      UserSettings settings,
      NotificationBoard board,
      MessageLog log,
      Tutorial tutorial,
      WatchedCity city) {
    Hints hints = new Hints(settings, board, log, tutorial, new Situations(city));
    city.events().subscribe(hints);
    board.subscribe(hints::noticeChanged);
    tutorial.subscribe(() ->
        tutorial
            .getEnd()
            .filter(end -> end.reason() == EndReason.FINISHED)
            .ifPresent(end ->
                Hint.explainedBy(end.lesson().key())
                    .forEach(hint -> settings.rememberHint(hint.name()))));
    return hints;
  }

  /** Lets go of the city played before, to explain what happens in {@code next}. */
  public void follow(WatchedCity next) {
    situations.getCity().events().unsubscribe(this);
    situations.follow(next);
    quiet = false;
    next.events().subscribe(this);
  }

  @Override
  public void censusChanged() {
    // the player may have switched the hints off since the last census
    optionsChanged();
    if (quiet) {
      quiet = false;
    } else if (settings.getOptions().hints() && board.isOpening() && !board.isShown()) {
      openFirst();
    }
  }

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    if (message == MicropolisMessage.ZONES_LOST_POWER) {
      // the notice of the outage says what these hints would say
      if (board.isOpening() && settings.getOptions().shows(message)) {
        settings.rememberHint(Hint.UNPOWERED_ZONE.name());
        settings.rememberHint(Hint.BROWNOUT.name());
      }
      return;
    }
    for (Hint hint : Hint.values()) {
      if (hint.getRaisedBy() == message) {
        situations.report(hint);
      }
    }
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    // a hint comes without a sound of its own
  }

  @Override
  public void fundsChanged() {
    // empty funds are explained at the census
  }

  /** Closes the open hint if the hints are off or the city no longer plays with its rule. */
  @Override
  public void optionsChanged() {
    if (board.isHintOpen()
        && opened != null
        && !(settings.getOptions().hints()
            && opened.isExplainedIn(situations.getCity().options().get()))) {
      board.dismiss();
    }
  }

  private void noticeChanged() {
    quiet |= noticeShown && !board.isShown();
    noticeShown = board.isShown();
  }

  private void openFirst() {
    for (Hint hint : Hint.values()) {
      if (isWanted(hint)) {
        Finding finding = situations.find(hint).orElse(null);
        if (finding != null) {
          open(hint, finding.place());
          return;
        }
      }
    }
  }

  private boolean isWanted(Hint hint) {
    return !settings.getSeenHints().contains(hint.name())
        && hint.isExplainedIn(situations.getCity().options().get())
        && tutorial.getStep().stream()
            .noneMatch(step -> Hint.explainedBy(step.lesson().key()).contains(hint));
  }

  private void open(Hint hint, @Nullable CityLocation place) {
    // the lambdas hold no city, because the message list keeps them
    if (board.openHint(hint.getShownAs(), () -> HintTexts.notice(hint, place))) {
      opened = hint;
      log.explain(
          hint.getRaisedBy(),
          () -> HintTexts.detail(hint),
          place == null ? null : new PlacedMessage(hint.getShownAs(), place));
      settings.rememberHint(hint.name());
    }
  }
}
