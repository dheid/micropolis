package micropolisj.gui.prompt;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ErrorReporterTest {
  private final FakePrompts prompts = new FakePrompts();
  private final List<String> shutdowns = new ArrayList<>();
  private final ErrorReporter errors = new ErrorReporter(prompts, () -> shutdowns.add("shutdown"));

  private static void fail() {
    throw new IllegalStateException("boom");
  }

  @Test
  void tellsThePlayerAboutAFailure() {
    errors.guard(ErrorReporterTest::fail);

    assertThat(prompts.getShown()).containsExactly("unexpected boom");
  }

  @Test
  void showsTheStackTraceOnRequest() {
    prompts.setErrorChoice(ErrorChoice.SHOW_DETAILS);
    errors.guard(ErrorReporterTest::fail);

    assertThat(prompts.getShown()).last().asString().contains("IllegalStateException: boom");
  }

  @Test
  void shutsDownWhenConfirmed() {
    prompts.setErrorChoice(ErrorChoice.SHUT_DOWN);
    prompts.setShutdownConfirmed(true);
    errors.guard(ErrorReporterTest::fail);

    assertThat(shutdowns).hasSize(1);
  }

  @Test
  void keepsRunningWhenShutdownIsNotConfirmed() {
    prompts.setErrorChoice(ErrorChoice.SHUT_DOWN);
    errors.guard(ErrorReporterTest::fail);

    assertThat(shutdowns).isEmpty();
  }
}
