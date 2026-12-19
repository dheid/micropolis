package micropolisj.presentation.client.text;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * The language the interface shows. When the default locale has changed since the last look (the
 * player chose another language), it tells the toolkit the new locale and then has every view that
 * holds formatted texts format them again, so that the whole interface switches without a restart.
 */
public final class ShownLanguage {
  private final Consumer<Locale> show;
  private final List<Runnable> refreshes;
  private Locale shown = Locale.getDefault();

  /**
   * @param show tells the toolkit the new locale, which it uses for the texts it draws itself
   * @param refreshes the views that keep formatted texts, each formatting them anew
   */
  public ShownLanguage(Consumer<Locale> show, List<Runnable> refreshes) {
    this.show = show;
    this.refreshes = List.copyOf(refreshes);
  }

  /** Switches the interface if the default locale is not the one shown. */
  public void update() {
    Locale now = Locale.getDefault();
    if (now.equals(shown)) {
      return;
    }
    shown = now;
    show.accept(now);
    refreshes.forEach(Runnable::run);
  }
}
