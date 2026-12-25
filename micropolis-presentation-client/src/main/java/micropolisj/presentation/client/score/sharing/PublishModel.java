package micropolisj.presentation.client.score.sharing;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CopyOnWriteArrayList;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.listing.OnlineNote;
import micropolisj.presentation.client.score.profile.ScoreProfile;
import micropolisj.presentation.client.score.publishing.NotSent;
import micropolisj.presentation.client.score.publishing.PublishOutcome;
import micropolisj.presentation.client.score.publishing.Sender;
import micropolisj.presentation.client.score.publishing.ServerAnswer;
import micropolisj.presentation.client.text.LocalizedNumbers;
import org.jspecify.annotations.Nullable;

/**
 * Publishes one result when the player says so, and shows beforehand what that sends. Only the
 * thread of the user interface may use it.
 */
public final class PublishModel {

  private final ScoreEntry entry;
  private final SharedResults shared;
  private final ScoreProfile profile;
  private final Sender sender;
  private final Clock clock;

  private final List<Runnable> listeners = new CopyOnWriteArrayList<>();

  /** What came of the last attempt of this dialog. */
  private @Nullable PublishOutcome outcome;

  PublishModel(
      ScoreEntry entry, SharedResults shared, ScoreProfile profile, Sender sender, Clock clock) {
    this.entry = entry;
    this.shared = shared;
    this.profile = profile;
    this.sender = sender;
    this.clock = clock;
    if (shared.isSending(entry)) {
      follow(shared.send(entry));
    }
  }

  public PublishView view() {
    Locale locale = LocalizedNumbers.gameLocale();
    List<CountryChoice> countries = CountryChoices.all(locale);
    String country = profile.country().orElse("");
    int chosen = 0;
    for (int index = 0; index < countries.size(); index++) {
      if (countries.get(index).code().equals(country)) {
        chosen = index;
      }
    }
    boolean open = canPublish();
    PublishedFields fields = new PublishedFields(entry, sender, locale);
    return new PublishView(
        fields.shown(
            countries.get(chosen).name(), LocalDate.ofInstant(clock.instant(), ZoneOffset.UTC)),
        fields.facts(),
        fields.alsoSent(),
        countries,
        chosen,
        status(),
        open,
        !open && !shared.isSending(entry));
  }

  /** Takes another public name, which later publications show too. */
  public void anotherName() {
    if (canPublish()) {
      profile.rollName();
      changed();
    }
  }

  /**
   * Chooses the country to show.
   *
   * @param code its ISO 3166 code, empty for none
   */
  public void chooseCountry(String code) {
    if (!canPublish()) {
      return;
    }
    if (code.isEmpty()) {
      profile.clearCountry();
    } else {
      profile.chooseCountry(code);
    }
    changed();
  }

  /** Sends the result. */
  public void publish() {
    if (canPublish()) {
      outcome = null;
      follow(shared.send(entry));
      changed();
    }
  }

  /** Calls the listener after every change; the result ends the subscription. */
  public Runnable subscribe(Runnable listener) {
    listeners.add(listener);
    Runnable unwatch = shared.subscribe(listener);
    return () -> {
      listeners.remove(listener);
      unwatch.run();
    };
  }

  private void follow(CompletionStage<PublishOutcome> sent) {
    sent.thenAccept(
            answer -> {
              outcome = answer;
              changed();
            })
        .exceptionally(e -> null);
  }

  private void changed() {
    listeners.forEach(Runnable::run);
  }

  private boolean canPublish() {
    if (shared.isSending(entry)) {
      return false;
    }
    // after a refusal the publication is forgotten, so this dialog must remember it
    if (outcome == ServerAnswer.REFUSED) {
      return false;
    }
    return outcome == NotSent.NOT_SAVED
        || shared.detail(entry).map(OnlineNote::publishable).orElse(false);
  }

  private String status() {
    if (shared.isSending(entry)) {
      return SharingTexts.text("highscore.publish.sending");
    }
    PublishOutcome answered = outcome;
    return answered == null
        ? shared.detail(entry).map(OnlineNote::sentence).orElse("")
        : SharingTexts.outcome(answered);
  }
}
