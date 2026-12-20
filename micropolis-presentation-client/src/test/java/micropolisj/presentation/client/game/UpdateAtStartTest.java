package micropolisj.presentation.client.game;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.update.StartupUpdates;
import micropolisj.presentation.client.update.UpdateCheck;
import micropolisj.presentation.client.update.UpdateResult;
import org.junit.jupiter.api.Test;

/** The start of the game: the one question, then the check, and what is announced. */
class UpdateAtStartTest {
  private static final Executor NOW = Runnable::run;
  private static final String LATEST =
      "{\"tag_name\":\"v2.10.0\",\"html_url\":\"https://github.com/dheid/micropolis/releases/tag/v2.10.0\",\"draft\":false,\"prerelease\":false}";

  private final FakePreferenceStore store = new FakePreferenceStore();
  private final FakeReleasePrompts prompts = new FakeReleasePrompts();
  private final List<Boolean> allowed = new ArrayList<>();
  private final List<UpdateResult> announced = new ArrayList<>();
  private boolean enabled;
  private int requests;

  private void start() {
    StartupUpdates updates =
        new StartupUpdates(
            store,
            Clock.fixed(Instant.parse("2026-12-20T08:00:00Z"), ZoneOffset.UTC),
            () -> enabled,
            new UpdateCheck(
                () -> {
                  requests++;
                  return LATEST;
                },
                "2.9.0"));
    UpdateAtStart.run(
        updates,
        prompts,
        allow -> {
          allowed.add(allow);
          enabled = allow;
        },
        NOW,
        NOW,
        announced::add);
  }

  @Test
  void asksAnewcomerAndChecksWhenTheyAllow() {
    prompts.setAccepted(true);
    start();

    assertThat(announced).hasSize(1);
  }

  @Test
  void makesNoRequestWhenTheyRefuse() {
    start();

    assertThat(requests).isZero();
  }

  @Test
  void remembersTheRefusal() {
    start();
    start();

    assertThat(prompts.getConsentAsked()).isEqualTo(1);
  }

  @Test
  void passesTheAnswerOn() {
    prompts.setAccepted(true);
    start();

    assertThat(allowed).containsExactly(true);
  }

  @Test
  void doesNotAskAgainWhoAlreadyOptedInInTheSettings() {
    enabled = true;
    store.storeBoolean("update_check_asked", true);
    start();

    assertThat(announced).hasSize(1);
  }
}
