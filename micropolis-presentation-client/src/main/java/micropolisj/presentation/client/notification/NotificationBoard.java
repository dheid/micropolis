package micropolisj.presentation.client.notification;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import com.google.common.base.Preconditions;
import java.net.URI;
import java.text.MessageFormat;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.text.HousingWording;
import org.jspecify.annotations.Nullable;

/**
 * The state of the notification pane, whatever draws it: the notice that is open, if any, and the
 * city it is about. Call it on the UI thread only, like the views that listen to it.
 */
public final class NotificationBoard {
  private MapSource city;
  private final Predicate<CityRule> rules;

  /** The open notification, or null while none is. */
  @Getter private @Nullable NotificationView view;

  private final Listeners listeners = new Listeners();
  private BooleanSupplier linkOpener = () -> false;
  private boolean opening = true;
  private final AdviceMemory advice = new AdviceMemory();

  private final NoticeWording wording;

  /** The message of the open notice, or null for a notice that is no city message. */
  @Getter private @Nullable MicropolisMessage openMessage;

  public NotificationBoard(MapSource city, Predicate<CityRule> rules, Supplier<GameMode> mode) {
    this.city = Preconditions.checkNotNull(city);
    this.rules = Preconditions.checkNotNull(rules);
    this.wording =
        new NoticeWording(
            mode, HousingWording.shortageIf(() -> rules.test(CityRule.HOUSING_FROM_DEMAND)));
  }

  /** Whether a notification is open. */
  public boolean isShown() {
    return view != null;
  }

  /** Closes the notification and lets go of the old city, to show notices about {@code next}. */
  public void showCity(MapSource next) {
    city = Preconditions.checkNotNull(next);
    advice.forget();
    dismiss();
  }

  /** Opens the notice of a message that has one, without a map if it has no place. */
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation place, int cityTime) {
    // remembered even while notices are off, so that switching them on does not repeat old news
    boolean news = advice.isNews(message, cityTime);
    if (news && opening && NotificationModel.opensNotice(message, rules)) {
      openMessage = message;
      wording.opens(message, city.tiles());
      open(wording.noticeOf(message, place));
    }
  }

  /**
   * Opens a notice about a newer release, which stays until the player closes it; its button opens
   * the release page with {@code browser}.
   */
  public void announceRelease(String version, String address, Predicate<URI> browser) {
    openMessage = null;
    linkOpener = () -> browser.test(URI.create(address));
    open(
        new Notice(
            STRINGS.getString("update.notice_title"),
            "",
            MessageFormat.format(STRINGS.getString("update.newer"), version),
            "",
            NoticeKind.INFO,
            null,
            address));
  }

  /** Opens the page the notice offers and closes it; it stays open if no browser starts. */
  public void openLink() {
    if (view != null && linkOpener.getAsBoolean()) {
      dismiss();
    }
  }

  /** Words the open notice in the new language, and tells the views. */
  public void languageChanged() {
    if (openMessage != null && view != null) {
      open(wording.noticeOf(openMessage, view.notice().location()));
    } else {
      listeners.run();
    }
  }

  /** Words the open notice for the mode of the city, which the player may have changed. */
  public void modeChanged() {
    if (openMessage != null && view != null) {
      Notice notice = wording.noticeOf(openMessage, view.notice().location());
      if (!notice.equals(view.notice())) {
        open(notice);
      }
    }
  }

  /** Whether messages open notices; switching it off closes the open one. */
  public void setOpening(boolean opening) {
    this.opening = opening;
    if (!opening && isShown()) {
      dismiss();
    }
  }

  /** Closes the notification, if one is open. */
  public void dismiss() {
    view = null;
    openMessage = null;
    listeners.run();
  }

  /** Has {@code listener} called whenever the notification opens or closes; returns the undo. */
  public Runnable subscribe(Runnable listener) {
    return listeners.add(listener);
  }

  private void open(Notice notice) {
    view = new NotificationView(notice, city);
    listeners.run();
  }
}
