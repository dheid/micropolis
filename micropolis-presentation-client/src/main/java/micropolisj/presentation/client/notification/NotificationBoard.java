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

  /** Whether messages open notices. */
  @Getter private boolean opening = true;

  private final AdviceMemory advice = new AdviceMemory();

  private final NoticeWording wording;

  /**
   * The message of the open notice, or the one whose layer of the small map a hint shows; null for
   * any other notice.
   */
  @Getter private @Nullable MicropolisMessage openMessage;

  /** Words the open notice anew, or null for a notice that keeps its words. */
  private @Nullable Supplier<Notice> rewording;

  /** Whether the open notice is a hint. */
  @Getter private boolean hintOpen;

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
      rewording = () -> wording.noticeOf(message, place);
      hintOpen = false;
      wording.opens(message, city.tiles());
      setView(wording.noticeOf(message, place));
      listeners.run();
    }
  }

  /**
   * Opens a hint, unless another notice is open or notices are off.
   *
   * @param shownAs the message whose layer of the small map shows what the hint is about
   * @param notice words the hint, also anew when the language changes
   * @return whether it is open
   */
  public boolean openHint(@Nullable MicropolisMessage shownAs, Supplier<Notice> notice) {
    if (!opening || view != null) {
      return false;
    }
    openMessage = shownAs;
    rewording = notice;
    hintOpen = true;
    setView(notice.get());
    listeners.run();
    return true;
  }

  /**
   * Opens a notice about a newer release, which stays until the player closes it; its button opens
   * the release page with {@code browser}.
   */
  public void announceRelease(String version, String address, Predicate<URI> browser) {
    openMessage = null;
    rewording = null;
    hintOpen = false;
    linkOpener = () -> browser.test(URI.create(address));
    setView(
        new Notice(
            STRINGS.getString("update.notice_title"),
            "",
            MessageFormat.format(STRINGS.getString("update.newer"), version),
            "",
            NoticeKind.INFO,
            null,
            address));
    listeners.run();
  }

  /** Opens the page the notice offers and closes it; it stays open if no browser starts. */
  public void openLink() {
    if (view != null && linkOpener.getAsBoolean()) {
      dismiss();
    }
  }

  /** Words the open notice in the new language, and tells the views. */
  public void languageChanged() {
    if (rewording != null && view != null) {
      setView(rewording.get());
      listeners.run();
    } else {
      listeners.run();
    }
  }

  /** Words the open notice for the mode of the city, which the player may have changed. */
  public void modeChanged() {
    if (rewording != null && view != null) {
      Notice notice = rewording.get();
      if (!notice.equals(view.notice())) {
        setView(notice);
        listeners.run();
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
    rewording = null;
    hintOpen = false;
    listeners.run();
  }

  /** Has {@code listener} called whenever the notification opens or closes; returns the undo. */
  public Runnable subscribe(Runnable listener) {
    return listeners.add(listener);
  }

  private void setView(Notice notice) {
    view = new NotificationView(notice, city);
  }
}
