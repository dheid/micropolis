package micropolisj.presentation.playtest.verify;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Optional;
import micropolisj.presentation.client.score.online.RefusalReason;
import org.junit.jupiter.api.Test;

class IsolationTest {

  @Test
  void refusesARecordWhoseCheckFails() {
    Optional<Verdict> verdict =
        Isolation.guard(() -> {
          throw new IllegalStateException("secret of the submission");
        });

    assertThat(verdict).contains(Verdict.refused(RefusalReason.DAMAGED));
  }

  @Test
  void refusesARecordThatOverflowsTheStack() {
    Optional<Verdict> verdict =
        Isolation.guard(() -> {
          throw new StackOverflowError();
        });

    assertThat(verdict).contains(Verdict.refused(RefusalReason.DAMAGED));
  }

  @Test
  void leavesARecordWhoseFilesCannotBeReadForTheNextStart() {
    Optional<Verdict> verdict =
        Isolation.guard(() -> {
          throw new UncheckedIOException(new IOException("disk"));
        });

    assertThat(verdict).isEmpty();
  }

  @Test
  void endsAfterAMemoryThatIsFull() {
    assertThatThrownBy(() ->
            Isolation.guard(() -> {
              throw new OutOfMemoryError();
            }))
        .isInstanceOf(OutOfMemoryError.class);
  }
}
