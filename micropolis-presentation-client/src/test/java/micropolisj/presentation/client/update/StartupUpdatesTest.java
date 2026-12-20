package micropolisj.presentation.client.update;

import static micropolisj.presentation.client.update.ReleaseAnswers.PAGE;
import static micropolisj.presentation.client.update.ReleaseAnswers.RUNNING;
import static micropolisj.presentation.client.update.ReleaseAnswers.TAG;
import static micropolisj.presentation.client.update.ReleaseAnswers.release;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import org.junit.jupiter.api.Test;

/** The daily check at the start, with a fixed clock and a server that counts its requests. */
class StartupUpdatesTest {
  private static final String MORNING = "2026-12-20T08:00:00Z";
  private static final String EVENING = "2026-12-20T23:00:00Z";
  private static final String NEXT_DAY = "2026-12-21T00:00:01Z";
  private static final String NEWEST_PAGE =
      "https://github.com/dheid/micropolis/releases/tag/v2.11.0";

  private final FakePreferenceStore store = new FakePreferenceStore();
  private final AtomicInteger requests = new AtomicInteger();
  private boolean enabled = true;
  private final String latest = release(TAG, PAGE);

  /** The check as the game runs it at {@code time}; the store carries what earlier runs noted. */
  private StartupUpdates startedAt(String time, String body) {
    ReleaseSource source =
        () -> {
          requests.incrementAndGet();
          return body;
        };
    Clock clock = Clock.fixed(Instant.parse(time), ZoneOffset.UTC);
    return new StartupUpdates(store, clock, () -> enabled, new UpdateCheck(source, RUNNING));
  }

  @Test
  void asksUntilThePlayerAnswered() {
    StartupUpdates updates = startedAt(MORNING, latest);
    boolean askedBefore = updates.mustAsk();
    updates.recordAnswer();

    assertThat(askedBefore && !updates.mustAsk()).isTrue();
  }

  @Test
  void announcesANewerRelease() {
    assertThat(startedAt(MORNING, latest).newerReleaseIfDue())
        .contains(new UpdateResult(UpdateStatus.NEWER, "2.10.0", PAGE));
  }

  @Test
  void makesNoRequestWithoutTheOptIn() {
    enabled = false;
    startedAt(MORNING, latest).newerReleaseIfDue();

    assertThat(requests).hasValue(0);
  }

  @Test
  void checksAtMostOncePerDay() {
    startedAt(MORNING, latest).newerReleaseIfDue();
    startedAt(EVENING, latest).newerReleaseIfDue();

    assertThat(requests).hasValue(1);
  }

  @Test
  void checksAgainTheNextDay() {
    startedAt(MORNING, latest).newerReleaseIfDue();
    startedAt(NEXT_DAY, latest).newerReleaseIfDue();

    assertThat(requests).hasValue(2);
  }

  @Test
  void announcesEachVersionOnce() {
    startedAt(MORNING, latest).newerReleaseIfDue();

    assertThat(startedAt(NEXT_DAY, latest).newerReleaseIfDue()).isEmpty();
  }

  @Test
  void announcesAVersionThatCameAfterTheOneAnnounced() {
    startedAt(MORNING, latest).newerReleaseIfDue();

    assertThat(startedAt(NEXT_DAY, release("v2.11.0", NEWEST_PAGE)).newerReleaseIfDue())
        .contains(new UpdateResult(UpdateStatus.NEWER, "2.11.0", NEWEST_PAGE));
  }

  @Test
  void staysSilentWhenOffline() {
    ReleaseSource offline =
        () -> {
          throw new IOException("offline");
        };
    Clock clock = Clock.fixed(Instant.parse(MORNING), ZoneOffset.UTC);

    assertThat(
            new StartupUpdates(store, clock, () -> enabled, new UpdateCheck(offline, RUNNING))
                .newerReleaseIfDue())
        .isEmpty();
  }
}
