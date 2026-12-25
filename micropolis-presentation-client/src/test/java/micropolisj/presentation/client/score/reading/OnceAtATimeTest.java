package micropolisj.presentation.client.score.reading;

import static java.nio.charset.StandardCharsets.US_ASCII;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class OnceAtATimeTest {

  private static final int FIRST = 1;

  private final List<String> requests = new ArrayList<>();

  private final AtomicReference<OnceAtATime> once = new AtomicReference<>();

  private final List<CompletableFuture<ListAnswer>> meanwhile = new ArrayList<>();

  /** A source that is asked for the same file again while its answer is on the way. */
  private ListAnswer slow(String path) {
    requests.add(path);
    if (requests.size() == FIRST) {
      meanwhile.add(once.get().answer(path));
    }
    return ListAnswer.found(path.getBytes(US_ASCII));
  }

  private OnceAtATime source() {
    once.set(new OnceAtATime(this::slow));
    return once.get();
  }

  @Test
  void asksOnceForAFileThatIsOnItsWay() {
    source().fetch("a");

    assertThat(requests).hasSize(1);
  }

  @Test
  void givesTheOthersTheSameAnswer() {
    ListAnswer answer = source().fetch("a");

    assertThat(meanwhile).singleElement().extracting(CompletableFuture::join).isSameAs(answer);
  }

  @Test
  void asksAgainAfterTheAnswer() {
    OnceAtATime source = source();
    source.fetch("a");
    source.fetch("a");

    assertThat(requests).hasSize(2);
  }
}
